package modelo.historico;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class SqliteSnapshotRepository implements SnapshotRepository {
    private static final int LIMITE = 50;
    private final Path caminho;

    public SqliteSnapshotRepository(Path caminho) {
        this.caminho = caminho;
    }

    @Override
    public void inicializar() throws HistoryException {
        try {
            Class.forName("org.sqlite.JDBC");
            if (caminho.getParent() != null) {
                Files.createDirectories(caminho.getParent());
            }
            try (Connection conexao = conectar(); Statement comando = conexao.createStatement()) {
                comando.execute("CREATE TABLE IF NOT EXISTS analysis ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                        + "created_at TEXT NOT NULL,"
                        + "last_checked_at TEXT NOT NULL,"
                        + "following_file TEXT NOT NULL,"
                        + "followers_file TEXT NOT NULL,"
                        + "following_count INTEGER NOT NULL,"
                        + "followers_count INTEGER NOT NULL)");
                comando.execute("CREATE TABLE IF NOT EXISTS snapshot_account ("
                        + "analysis_id INTEGER NOT NULL REFERENCES analysis(id) ON DELETE CASCADE,"
                        + "relation TEXT NOT NULL CHECK (relation IN ('FOLLOWING','FOLLOWER')),"
                        + "username TEXT NOT NULL,"
                        + "display TEXT NOT NULL,"
                        + "position INTEGER NOT NULL,"
                        + "PRIMARY KEY (analysis_id, relation, username))");
                comando.execute("CREATE INDEX IF NOT EXISTS idx_snapshot_account "
                        + "ON snapshot_account(analysis_id, relation, position)");
            }
        } catch (ClassNotFoundException e) {
            throw new HistoryException("Driver SQLite não encontrado. Adicione o jar do sqlite-jdbc em lib/.", e);
        } catch (Exception e) {
            throw new HistoryException("Não foi possível inicializar o histórico: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Snapshot> buscarUltimo() throws HistoryException {
        String sql = "SELECT id, created_at, last_checked_at, following_file, followers_file "
                + "FROM analysis ORDER BY created_at DESC, id DESC LIMIT 1";
        try (Connection conexao = conectar();
                Statement comando = conexao.createStatement();
                ResultSet resultado = comando.executeQuery(sql)) {
            if (!resultado.next()) {
                return Optional.empty();
            }
            long id = resultado.getLong("id");
            Instant criadoEm = Instant.parse(resultado.getString("created_at"));
            Instant checadoEm = Instant.parse(resultado.getString("last_checked_at"));
            String arquivoSeguindo = resultado.getString("following_file");
            String arquivoSeguidores = resultado.getString("followers_file");

            LinkedHashSet<String> seguindo = new LinkedHashSet<>();
            LinkedHashSet<String> seguidores = new LinkedHashSet<>();
            Map<String, String> exibicao = new LinkedHashMap<>();
            String sqlContas = "SELECT relation, username, display FROM snapshot_account "
                    + "WHERE analysis_id = ? ORDER BY relation, position";
            try (PreparedStatement consulta = conexao.prepareStatement(sqlContas)) {
                consulta.setLong(1, id);
                try (ResultSet contas = consulta.executeQuery()) {
                    while (contas.next()) {
                        String relation = contas.getString("relation");
                        String usuario = contas.getString("username");
                        exibicao.putIfAbsent(usuario, contas.getString("display"));
                        if ("FOLLOWING".equals(relation)) {
                            seguindo.add(usuario);
                        } else {
                            seguidores.add(usuario);
                        }
                    }
                }
            }
            return Optional.of(new Snapshot(
                    id, criadoEm, checadoEm, arquivoSeguindo, arquivoSeguidores, seguindo, seguidores, exibicao));
        } catch (SQLException e) {
            throw new HistoryException("Não foi possível carregar a última análise: " + e.getMessage(), e);
        }
    }

    @Override
    public long inserir(Snapshot snapshot) throws HistoryException {
        String sqlAnalise = "INSERT INTO analysis "
                + "(created_at, last_checked_at, following_file, followers_file, following_count, followers_count) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlConta = "INSERT INTO snapshot_account "
                + "(analysis_id, relation, username, display, position) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = conectar()) {
            conexao.setAutoCommit(false);
            try {
                long id;
                try (PreparedStatement comando = conexao.prepareStatement(sqlAnalise, Statement.RETURN_GENERATED_KEYS)) {
                    comando.setString(1, snapshot.criadoEm().toString());
                    comando.setString(2, snapshot.checadoEm().toString());
                    comando.setString(3, snapshot.arquivoSeguindo());
                    comando.setString(4, snapshot.arquivoSeguidores());
                    comando.setInt(5, snapshot.seguindo().size());
                    comando.setInt(6, snapshot.seguidores().size());
                    comando.executeUpdate();
                    try (ResultSet chaves = comando.getGeneratedKeys()) {
                        chaves.next();
                        id = chaves.getLong(1);
                    }
                }
                try (PreparedStatement comando = conexao.prepareStatement(sqlConta)) {
                    escreverConjunto(comando, id, "FOLLOWING", snapshot.seguindo(), snapshot.exibicao());
                    escreverConjunto(comando, id, "FOLLOWER", snapshot.seguidores(), snapshot.exibicao());
                }
                try (Statement comando = conexao.createStatement()) {
                    comando.executeUpdate("DELETE FROM analysis WHERE id IN ("
                            + "SELECT id FROM analysis ORDER BY created_at DESC, id DESC "
                            + "LIMIT -1 OFFSET " + LIMITE + ")");
                }
                conexao.commit();
                return id;
            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new HistoryException("Não foi possível salvar a análise: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizarChecagem(long id, Instant checadoEm, String arquivoSeguindo, String arquivoSeguidores)
            throws HistoryException {
        String sql = "UPDATE analysis SET last_checked_at = ?, following_file = ?, followers_file = ? WHERE id = ?";
        try (Connection conexao = conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, checadoEm.toString());
            comando.setString(2, arquivoSeguindo);
            comando.setString(3, arquivoSeguidores);
            comando.setLong(4, id);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new HistoryException("Não foi possível atualizar a checagem: " + e.getMessage(), e);
        }
    }

    @Override
    public void limpar() throws HistoryException {
        try (Connection conexao = conectar(); Statement comando = conexao.createStatement()) {
            comando.executeUpdate("DELETE FROM analysis");
            comando.executeUpdate("DELETE FROM sqlite_sequence WHERE name = 'analysis'");
        } catch (SQLException e) {
            throw new HistoryException("Não foi possível limpar o histórico: " + e.getMessage(), e);
        }
    }

    @Override
    public int contar() throws HistoryException {
        try (Connection conexao = conectar();
                Statement comando = conexao.createStatement();
                ResultSet resultado = comando.executeQuery("SELECT COUNT(*) FROM analysis")) {
            resultado.next();
            return resultado.getInt(1);
        } catch (SQLException e) {
            throw new HistoryException("Não foi possível contar as análises: " + e.getMessage(), e);
        }
    }

    private Connection conectar() throws SQLException {
        Connection conexao = DriverManager.getConnection("jdbc:sqlite:" + caminho.toAbsolutePath());
        try (Statement comando = conexao.createStatement()) {
            comando.execute("PRAGMA foreign_keys = ON");
        }
        return conexao;
    }

    private static void escreverConjunto(
            PreparedStatement comando, long id, String relation, Set<String> usuarios, Map<String, String> exibicao)
            throws SQLException {
        int posicao = 0;
        for (String usuario : usuarios) {
            comando.setLong(1, id);
            comando.setString(2, relation);
            comando.setString(3, usuario);
            comando.setString(4, exibicao.getOrDefault(usuario, usuario));
            comando.setInt(5, posicao++);
            comando.addBatch();
        }
        comando.executeBatch();
    }
}
