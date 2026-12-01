package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableRowSorter;

import modelo.AnalysisResult;
import modelo.Analyzer;
import modelo.ExportException;
import modelo.ExportKind;
import modelo.ExportWriter;
import modelo.UsernameExtraction;
import modelo.UsernameExtractor;
import modelo.historico.DiffResult;
import modelo.historico.DiffService;
import modelo.historico.HistoryException;
import modelo.historico.Snapshot;
import modelo.historico.SnapshotRepository;
import modelo.historico.SqliteSnapshotRepository;

public final class AnalyzerFrame extends javax.swing.JFrame {
    private static final long serialVersionUID = 1L;
    private static final String[] TITULOS = {
        "Não retribuem",
        "Novos seguidores",
        "Deixaram de seguir você",
        "Você passou a seguir",
        "Você deixou de seguir",
        "Passaram a retribuir",
        "Deixaram de retribuir",
        "Ainda não retribuem"
    };

    private final transient Analyzer analyzer = new Analyzer();
    private final transient DiffService diffService = new DiffService();
    private final transient SnapshotRepository repositorio;
    private final boolean historicoDisponivel;
    private final FileSlotCard cardSeguindo;
    private final FileSlotCard cardSeguidores;
    private final transient List<JTable> tabelas = new ArrayList<>();
    private final transient List<TableRowSorter<ResultTableModel>> ordenadores = new ArrayList<>();
    private final ResultTableModel tabelaModelo = new ResultTableModel();
    private final JTabbedPane abas = new JTabbedPane();
    private final JTextField busca = new JTextField();
    private final JLabel status = new JLabel("Arraste os dois arquivos para a janela");
    private final JButton botaoAnalisar = new JButton("Analisar");
    private final JButton botaoLimpar = new JButton("Limpar");
    private final JButton botaoExportar = new JButton("Exportar visíveis");
    private final JButton botaoLimparHistorico = new JButton("Limpar histórico");

    private JLabel historicoResumo;
    private transient List<List<ResultItem>> itensPorAba = List.of();
    private boolean analisando;

    public AnalyzerFrame() {
        UiTheme.aplicar();
        SqliteSnapshotRepository repositorioLocal = new SqliteSnapshotRepository(
                Paths.get(System.getProperty("user.home"), ".instagram-analyzer", "history.db"));
        boolean disponivel;
        try {
            repositorioLocal.inicializar();
            disponivel = true;
        } catch (HistoryException e) {
            disponivel = false;
            System.err.println(e.getMessage());
        }
        this.repositorio = repositorioLocal;
        this.historicoDisponivel = disponivel;
        this.cardSeguindo = new FileSlotCard(
                ExportKind.SEGUINDO, caminho -> definirArquivo(ExportKind.SEGUINDO, caminho));
        this.cardSeguidores = new FileSlotCard(
                ExportKind.SEGUIDORES, caminho -> definirArquivo(ExportKind.SEGUIDORES, caminho));

        montarInterface();
        configurarEventos();
        atualizarResumoHistorico();
        if (!historicoDisponivel) {
            botaoLimparHistorico.setEnabled(false);
        }
    }

    private void montarInterface() {
        setTitle("InstagramAnalyser");
        setSize(1120, 720);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setBackground(UiTheme.FUNDO);

        JPanel raiz = new JPanel(new BorderLayout(16, 16));
        raiz.setBackground(UiTheme.FUNDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        setContentPane(raiz);

        raiz.add(criarCabecalho(), BorderLayout.NORTH);
        JSplitPane meio = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, criarPainelEntrada(), criarPainelResultado());
        meio.setResizeWeight(0.28);
        meio.setDividerLocation(330);
        meio.setBorder(null);
        meio.setBackground(UiTheme.FUNDO);
        raiz.add(meio, BorderLayout.CENTER);
        raiz.add(criarRodape(), BorderLayout.SOUTH);
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        JLabel titulo = new JLabel("InstagramAnalyser");
        titulo.setFont(UiTheme.fonte(Font.BOLD, 24));
        JLabel subtitulo = new JLabel(
                "Descubra quem não retribui o follow e acompanhe mudanças entre análises");
        subtitulo.setFont(UiTheme.fonte(Font.PLAIN, 13));
        subtitulo.setForeground(UiTheme.SUAVE);
        historicoResumo = new JLabel("Histórico");
        historicoResumo.setFont(UiTheme.fonte(Font.PLAIN, 12));
        historicoResumo.setForeground(UiTheme.SUAVE);
        painel.add(titulo, BorderLayout.NORTH);
        painel.add(subtitulo, BorderLayout.SOUTH);
        painel.add(historicoResumo, BorderLayout.EAST);
        return painel;
    }

    private JPanel criarPainelEntrada() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBackground(UiTheme.PAINEL);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDA),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel titulo = new JLabel("Arquivos do Instagram");
        titulo.setFont(UiTheme.fonte(Font.BOLD, 15));
        JLabel instrucao = new JLabel(
                "<html>Solte <b>following</b> e <b>followers</b> aqui<br>ou use os botões de seleção</html>");
        instrucao.setFont(UiTheme.fonte(Font.PLAIN, 12));
        instrucao.setForeground(UiTheme.SUAVE);

        cardSeguindo.setAlignmentX(LEFT_ALIGNMENT);
        cardSeguidores.setAlignmentX(LEFT_ALIGNMENT);
        painel.add(titulo);
        painel.add(Box.createVerticalStrut(6));
        painel.add(instrucao);
        painel.add(Box.createVerticalStrut(16));
        painel.add(cardSeguindo);
        painel.add(Box.createVerticalStrut(12));
        painel.add(cardSeguidores);
        painel.add(Box.createVerticalGlue());

        JLabel dica = new JLabel("JSON e HTML aceitos · até 50 análises salvas");
        dica.setFont(UiTheme.fonte(Font.PLAIN, 11));
        dica.setForeground(UiTheme.SUAVE);
        painel.add(dica);
        return painel;
    }

    private JPanel criarPainelResultado() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(UiTheme.PAINEL);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDA),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));

        JLabel titulo = new JLabel("Resultado da análise");
        titulo.setFont(UiTheme.fonte(Font.BOLD, 15));
        busca.setToolTipText("Filtrar usuários por nome");
        busca.setPreferredSize(new Dimension(260, 28));

        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setOpaque(false);
        barra.add(titulo, BorderLayout.WEST);
        barra.add(busca, BorderLayout.EAST);

        for (String tituloAba : TITULOS) {
            adicionarAba(tituloAba);
        }
        painel.add(barra, BorderLayout.NORTH);
        painel.add(abas, BorderLayout.CENTER);
        return painel;
    }

    private void adicionarAba(String titulo) {
        JTable tabela = new JTable(tabelaModelo);
        tabela.setRowHeight(28);
        tabela.setFont(UiTheme.fonte(Font.PLAIN, 13));
        tabela.setGridColor(UiTheme.BORDA);
        tabela.setSelectionBackground(UiTheme.DESTAQUE);
        tabela.setSelectionForeground(Color.WHITE);
        TableRowSorter<ResultTableModel> ordenador = new TableRowSorter<>(tabelaModelo);
        tabela.setRowSorter(ordenador);
        tabelas.add(tabela);
        ordenadores.add(ordenador);
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDA));
        abas.addTab(titulo + " (0)", scroll);
    }

    private JPanel criarRodape() {
        JPanel painel = new JPanel(new BorderLayout(8, 0));
        painel.setOpaque(false);
        status.setFont(UiTheme.fonte(Font.PLAIN, 12));
        status.setForeground(UiTheme.SUAVE);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(botaoLimparHistorico);
        botoes.add(botaoExportar);
        botoes.add(botaoLimpar);
        botoes.add(botaoAnalisar);
        painel.add(status, BorderLayout.WEST);
        painel.add(botoes, BorderLayout.EAST);
        return painel;
    }

    private void configurarEventos() {
        botaoAnalisar.addActionListener(e -> analisar());
        botaoLimpar.addActionListener(e -> limparTudo());
        botaoExportar.addActionListener(e -> exportar());
        botaoLimparHistorico.addActionListener(e -> limparHistorico());

        FileDropHandler.Listener listener = new FileDropHandler.Listener() {
            @Override
            public void arquivosSoltos(List<Path> arquivos) {
                definirArquivos(arquivos);
            }

            @Override
            public void arrastando(boolean ativo) {
                cardSeguindo.destacar(ativo);
                cardSeguidores.destacar(ativo);
            }
        };
        FileDropHandler.instalar(this, listener);
        FileDropHandler.instalar(cardSeguindo, listener);
        FileDropHandler.instalar(cardSeguidores, listener);

        DocumentListener filtro = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aplicarFiltro();
            }
        };
        busca.getDocument().addDocumentListener(filtro);
        abas.addChangeListener(e -> {
            int indice = abas.getSelectedIndex();
            if (indice >= 0 && indice < itensPorAba.size()) {
                tabelaModelo.definir(itensPorAba.get(indice));
            }
            aplicarFiltro();
        });
    }

    private void definirArquivos(List<Path> arquivos) {
        List<Path> validos = new ArrayList<>();
        for (Path caminho : arquivos) {
            if (Files.isRegularFile(caminho) && extensaoPermitida(caminho)) {
                validos.add(caminho);
            }
        }
        if (validos.isEmpty()) {
            aviso("Use arquivos .json ou .html do Instagram.");
            return;
        }

        FileAssignment atribuicao = new FileAssignment(cardSeguindo.caminho(), cardSeguidores.caminho());
        List<Path> semTipo = new ArrayList<>();
        for (Path caminho : validos) {
            ExportKind tipo = ExportKind.detectar(caminho);
            if (tipo == null) {
                semTipo.add(caminho);
            } else {
                atribuicao.registrar(tipo, caminho);
            }
        }

        for (Path caminho : semTipo) {
            int escolha = JOptionPane.showOptionDialog(
                    this,
                    "Este arquivo é de quem?\n" + caminho.getFileName(),
                    "Classificar arquivo",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new Object[]{"Seguindo", "Seguidores", "Ignorar"},
                    "Ignorar");
            if (escolha == 2 || escolha == JOptionPane.CLOSED_OPTION) {
                continue;
            }
            atribuicao.registrar(escolha == 0 ? ExportKind.SEGUINDO : ExportKind.SEGUIDORES, caminho);
        }

        for (String mensagem : atribuicao.avisos()) {
            aviso(mensagem);
        }
        if (atribuicao.novos().isEmpty()) {
            aviso("Nenhum arquivo novo foi classificado.");
            return;
        }
        if (atribuicao.temConflito()) {
            aviso("O mesmo arquivo foi classificado nos dois lados. Os campos foram mantidos.");
            return;
        }
        for (Map.Entry<ExportKind, Path> entrada : atribuicao.novos().entrySet()) {
            card(entrada.getKey()).definir(entrada.getValue());
        }
        status.setText("Arquivos prontos: " + (atribuicao.completo() ? 2 : 1) + " de 2");
        if (atribuicao.completo()) {
            analisar();
        }
    }

    private void definirArquivo(ExportKind tipo, Path caminho) {
        FileAssignment atribuicao = new FileAssignment(cardSeguindo.caminho(), cardSeguidores.caminho());
        atribuicao.registrar(tipo, caminho);
        if (atribuicao.temConflito()) {
            aviso("O mesmo arquivo não pode ser usado nos dois lados.");
            return;
        }
        for (Map.Entry<ExportKind, Path> entrada : atribuicao.novos().entrySet()) {
            card(entrada.getKey()).definir(entrada.getValue());
        }
        status.setText(tipo.rotulo() + ": " + caminho.getFileName());
        if (atribuicao.completo()) {
            analisar();
        }
    }

    private void analisar() {
        if (analisando) {
            return;
        }
        Path arquivoSeguindo = cardSeguindo.caminho();
        Path arquivoSeguidores = cardSeguidores.caminho();
        if (arquivoSeguindo == null || arquivoSeguidores == null) {
            aviso("Selecione os dois arquivos antes de analisar.");
            return;
        }
        analisando = true;
        setBotoesOcupados(true);
        status.setText("Lendo arquivos e comparando com o histórico...");

        SwingWorker<AnaliseBundle, Void> tarefa = new SwingWorker<>() {
            @Override
            protected AnaliseBundle doInBackground() throws Exception {
                UsernameExtraction extracaoSeguindo = UsernameExtractor.extrair(arquivoSeguindo);
                UsernameExtraction extracaoSeguidores = UsernameExtractor.extrair(arquivoSeguidores);
                LinkedHashSet<String> seguindo = extracaoSeguindo.usuarios();
                LinkedHashSet<String> seguidores = extracaoSeguidores.usuarios();
                AnalysisResult resultado = analyzer.analisar(seguindo, seguidores);
                Snapshot anterior = historicoDisponivel
                        ? repositorio.buscarUltimo().orElse(null)
                        : null;
                DiffResult diff = diffService.comparar(anterior, seguindo, seguidores);
                Instant agora = Instant.now();
                boolean semMudanca = anterior != null
                        && anterior.seguindo().equals(seguindo)
                        && anterior.seguidores().equals(seguidores);
                boolean salvou = false;
                if (historicoDisponivel) {
                    if (semMudanca) {
                        repositorio.atualizarChecagem(
                                anterior.id(), agora, arquivoSeguindo.toString(), arquivoSeguidores.toString());
                    } else {
                        Map<String, String> exibicao = new LinkedHashMap<>(extracaoSeguindo.exibicao());
                        extracaoSeguidores.exibicao().forEach(exibicao::putIfAbsent);
                        repositorio.inserir(new Snapshot(
                                0, agora, agora, arquivoSeguindo.toString(), arquivoSeguidores.toString(),
                                seguindo, seguidores, exibicao));
                        salvou = true;
                    }
                }
                return new AnaliseBundle(resultado, diff, anterior, salvou, semMudanca);
            }

            @Override
            protected void done() {
                analisando = false;
                setBotoesOcupados(false);
                try {
                    mostrar(get());
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    String mensagem = causa instanceof ExportException || causa instanceof HistoryException
                            ? causa.getMessage()
                            : "Erro inesperado: " + causa.getMessage();
                    JOptionPane.showMessageDialog(
                            AnalyzerFrame.this, mensagem, "Não foi possível analisar", JOptionPane.ERROR_MESSAGE);
                    status.setText("Falha na análise");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    status.setText("Análise cancelada");
                }
            }
        };
        tarefa.execute();
    }

    private void mostrar(AnaliseBundle bundle) {
        List<List<ResultItem>> grupos = List.of(
                itens(bundle.resultado().naoReciprocos(), "Não retribui"),
                itens(bundle.diff().novosSeguidores(), "Novo seguidor"),
                itens(bundle.diff().deixaramDeSeguirVoce(), "Deixou de seguir você"),
                itens(bundle.diff().voceSeguiu(), "Você passou a seguir"),
                itens(bundle.diff().voceDeixouDeSeguir(), "Você deixou de seguir"),
                itens(bundle.diff().comecaramASeguirDeVolta(), "Passou a retribuir"),
                itens(bundle.diff().deixaramDeRetribuir(), "Deixou de retribuir"),
                itens(bundle.diff().aindaNaoRetribuem(), "Ainda não retribui"));
        itensPorAba = grupos;
        for (int i = 0; i < TITULOS.length; i++) {
            abas.setTitleAt(i, TITULOS[i] + " (" + grupos.get(i).size() + ")");
        }
        int selecionada = abas.getSelectedIndex();
        tabelaModelo.definir(grupos.get(selecionada));
        aplicarFiltro();

        String referencia;
        if (!historicoDisponivel) {
            referencia = "sem histórico";
        } else if (bundle.diff().primeiraAnalise()) {
            referencia = "primeira análise salva";
        } else {
            referencia = "análise de " + formatar(bundle.baseline().criadoEm());
        }
        String acao;
        if (!historicoDisponivel) {
            acao = "Análise concluída";
        } else if (bundle.salvou()) {
            acao = "Novo snapshot salvo";
        } else if (bundle.semMudanca()) {
            acao = "Sem mudanças; checagem atualizada";
        } else {
            acao = "Análise concluída";
        }
        status.setText(acao + " · comparado com " + referencia
                + " · " + bundle.resultado().naoReciprocos().size() + " não retribuem");
        atualizarResumoHistorico();
    }

    private List<ResultItem> itens(Collection<String> usuarios, String situacao) {
        List<ResultItem> resultado = new ArrayList<>();
        for (String usuario : usuarios) {
            resultado.add(new ResultItem(usuario, situacao));
        }
        return resultado;
    }

    private void aplicarFiltro() {
        String texto = busca.getText().trim();
        Pattern padrao = texto.isEmpty() ? null : Pattern.compile("(?i)" + Pattern.quote(texto));
        for (TableRowSorter<ResultTableModel> ordenador : ordenadores) {
            if (padrao == null) {
                ordenador.setRowFilter(null);
            } else {
                ordenador.setRowFilter(javax.swing.RowFilter.regexFilter(padrao.pattern(), 0, 1));
            }
        }
    }

    private void exportar() {
        if (itensPorAba.isEmpty()) {
            aviso("Faça uma análise antes de exportar.");
            return;
        }
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Exportar usuários visíveis");
        seletor.setSelectedFile(new File("instagram-" + (abas.getSelectedIndex() + 1) + ".csv"));
        seletor.setFileFilter(new FileNameExtensionFilter("CSV ou TXT", "csv", "txt"));
        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path destino = seletor.getSelectedFile().toPath();
        String nome = destino.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!nome.endsWith(".csv") && !nome.endsWith(".txt")) {
            destino = Paths.get(destino.toString() + ".csv");
        }

        JTable tabela = tabelas.get(abas.getSelectedIndex());
        List<String> usuarios = new ArrayList<>();
        for (int linha = 0; linha < tabela.getRowCount(); linha++) {
            int modelo = tabela.convertRowIndexToModel(linha);
            usuarios.add(tabelaModelo.itens().get(modelo).usuario());
        }
        if (usuarios.isEmpty()) {
            aviso("Nenhum usuário visível para exportar.");
            return;
        }
        try {
            ExportWriter.escrever(destino, usuarios);
            status.setText(usuarios.size() + " usuários exportados para " + destino.getFileName());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Falha ao exportar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparHistorico() {
        if (!historicoDisponivel) {
            return;
        }
        int escolha = JOptionPane.showConfirmDialog(
                this,
                "Apagar todas as análises salvas? Esta ação não pode ser desfeita.",
                "Limpar histórico",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (escolha != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            repositorio.limpar();
            atualizarResumoHistorico();
            status.setText("Histórico limpo. A próxima análise será a primeira.");
        } catch (HistoryException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Falha ao limpar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparTudo() {
        cardSeguindo.definir(null);
        cardSeguidores.definir(null);
        itensPorAba = List.of();
        for (int i = 0; i < TITULOS.length; i++) {
            abas.setTitleAt(i, TITULOS[i] + " (0)");
        }
        tabelaModelo.definir(List.of());
        busca.setText("");
        status.setText("Arraste os dois arquivos para a janela");
    }

    private void atualizarResumoHistorico() {
        if (historicoResumo == null) {
            return;
        }
        if (!historicoDisponivel) {
            historicoResumo.setText("Histórico indisponível");
            historicoResumo.setForeground(UiTheme.PERIGO);
            return;
        }
        try {
            int quantidade = repositorio.contar();
            historicoResumo.setText(quantidade + (quantidade == 1 ? " análise salva" : " análises salvas"));
            historicoResumo.setForeground(UiTheme.SUAVE);
        } catch (HistoryException e) {
            historicoResumo.setText("Histórico indisponível");
            historicoResumo.setForeground(UiTheme.PERIGO);
        }
    }

    private void setBotoesOcupados(boolean ocupado) {
        botaoAnalisar.setEnabled(!ocupado);
        botaoLimpar.setEnabled(!ocupado);
        botaoExportar.setEnabled(!ocupado);
        botaoLimparHistorico.setEnabled(!ocupado && historicoDisponivel);
    }

    private void aviso(String mensagem) {
        status.setText(mensagem);
    }

    private FileSlotCard card(ExportKind tipo) {
        return tipo == ExportKind.SEGUINDO ? cardSeguindo : cardSeguidores;
    }

    private static boolean extensaoPermitida(Path caminho) {
        String nome = caminho.getFileName().toString().toLowerCase(Locale.ROOT);
        return nome.endsWith(".json") || nome.endsWith(".html") || nome.endsWith(".htm");
    }

    private static String formatar(Instant instante) {
        return DateTimeFormatter.ofPattern("dd/MM HH:mm")
                .withZone(ZoneId.systemDefault())
                .format(instante);
    }

    private record AnaliseBundle(
            AnalysisResult resultado,
            DiffResult diff,
            Snapshot baseline,
            boolean salvou,
            boolean semMudanca) {
    }
}
