package modelo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import modelo.historico.DiffResult;
import modelo.historico.DiffService;
import modelo.historico.Snapshot;
import modelo.historico.SqliteSnapshotRepository;

public final class AnalyserCheck {

    public static void main(String[] args) throws Exception {
        testarExtracaoJson();
        testarExtracaoHtml();
        testarDedupeCaixa();
        testarAnalise();
        testarListasVazias();
        testarDiff();
        testarHistorico();
        System.out.println("Todos os testes passaram.");
    }

    private static void testarExtracaoJson() throws Exception {
        Path diretorio = Files.createTempDirectory("analyser-json");
        Path arquivo = diretorio.resolve("following.json");
        String conteudo = "[\n"
                + "  {\"title\":\"ana\",\"string_list_data\":[{\"href\":\"https://www.instagram.com/_u/ana/\",\"value\":\"ana\"}]},\n"
                + "  {\"title\":\"Bruno Dev\",\"string_list_data\":[{\"href\":\"https://www.instagram.com/_u/bruno/\",\"value\":\"bruno\"}]},\n"
                + "  {\"title\":\"carla\",\"string_list_data\":[{\"href\":\"https://www.instagram.com/carla/\",\"value\":\"carla\"}]}\n"
                + "]";
        Files.writeString(arquivo, conteudo, StandardCharsets.UTF_8);
        UsernameExtraction extracao = UsernameExtractor.extrair(arquivo);
        igual(List.of("ana", "bruno", "carla"), List.copyOf(extracao.usuarios()), "ordem JSON");
        igual("bruno", extracao.exibicao("bruno"), "exibição JSON");
        conferir(!extracao.usuarios().contains("_u"), "segmento _u ignorado no JSON");
    }

    private static void testarExtracaoHtml() throws Exception {
        Path diretorio = Files.createTempDirectory("analyser-html");
        Path arquivo = diretorio.resolve("followers.html");
        String conteudo = "<html><body>\n"
                + "<a href=\"https://www.instagram.com/diego/\">@diego</a>\n"
                + "<a href='https://instagram.com/ELA/'>ela</a>\n"
                + "<a href=\"https://www.instagram.com/_u/fabio/\">fabio</a>\n"
                + "</body></html>";
        Files.writeString(arquivo, conteudo, StandardCharsets.UTF_8);
        UsernameExtraction extracao = UsernameExtractor.extrair(arquivo);
        igual(List.of("diego", "ela", "fabio"), List.copyOf(extracao.usuarios()), "ordem HTML");
        conferir(!extracao.usuarios().contains("_u"), "segmento _u ignorado no HTML");
    }

    private static void testarDedupeCaixa() throws Exception {
        Path diretorio = Files.createTempDirectory("analyser-caixa");
        Path arquivo = diretorio.resolve("following.json");
        String conteudo = "["
                + "{\"title\":\"UsuarioABC\",\"string_list_data\":[{\"href\":\"https://www.instagram.com/UsuarioABC/\"}]},"
                + "{\"title\":\"usuarioabc\",\"string_list_data\":[{\"value\":\"USUARIOABC\"}]}]";
        Files.writeString(arquivo, conteudo, StandardCharsets.UTF_8);
        UsernameExtraction extracao = UsernameExtractor.extrair(arquivo);
        conferir(extracao.usuarios().size() == 1, "dedupe por capitalização");
        igual("usuarioabc", extracao.usuarios().iterator().next(), "normalização lowercase");
    }

    private static void testarAnalise() {
        LinkedHashSet<String> seguindo = new LinkedHashSet<>(List.of("ana", "bruno", "carla"));
        LinkedHashSet<String> seguidores = new LinkedHashSet<>(List.of("ana", "carla"));
        AnalysisResult resultado = new Analyzer().analisar(seguindo, seguidores);
        igual(List.of("bruno"), List.copyOf(resultado.naoReciprocos()), "não recíprocos");
        conferir(resultado.reciprocos() == 2, "contador de recíprocos");
    }

    private static void testarListasVazias() {
        LinkedHashSet<String> vazio = new LinkedHashSet<>();
        Analyzer analyzer = new Analyzer();

        AnalysisResult semSeguindo = analyzer.analisar(vazio, new LinkedHashSet<>(List.of("ana")));
        conferir(semSeguindo.naoReciprocos().isEmpty(), "seguindo vazio");
        conferir(semSeguindo.reciprocos() == 0, "recíprocos com seguindo vazio");

        AnalysisResult semSeguidores = analyzer.analisar(new LinkedHashSet<>(List.of("ana")), vazio);
        igual(List.of("ana"), List.copyOf(semSeguidores.naoReciprocos()), "seguidores vazios");

        AnalysisResult ambosVazios = analyzer.analisar(vazio, vazio);
        conferir(ambosVazios.naoReciprocos().isEmpty(), "ambas listas vazias");
        conferir(ambosVazios.totalSeguindo() == 0 && ambosVazios.totalSeguidores() == 0, "contadores zerados");
    }

    private static void testarDiff() {
        LinkedHashSet<String> seguindoAnterior = new LinkedHashSet<>(List.of("ana", "bruno", "carla", "duda"));
        LinkedHashSet<String> seguidoresAnteriores = new LinkedHashSet<>(List.of("ana", "carla", "eva"));
        LinkedHashSet<String> seguindoAtual = new LinkedHashSet<>(List.of("ana", "bruno", "carla", "novo"));
        LinkedHashSet<String> seguidoresAtuais = new LinkedHashSet<>(List.of("ana", "bruno", "eva", "novo"));
        Snapshot anterior = new Snapshot(
                1, Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z"),
                "following.json", "followers.json", seguindoAnterior, seguidoresAnteriores, Map.of());

        DiffResult diff = new DiffService().comparar(anterior, seguindoAtual, seguidoresAtuais);
        igual(List.of("bruno", "novo"), diff.novosSeguidores(), "novos seguidores");
        igual(List.of("carla"), diff.deixaramDeSeguirVoce(), "deixaram de seguir você");
        igual(List.of("novo"), diff.voceSeguiu(), "você seguiu");
        igual(List.of("duda"), diff.voceDeixouDeSeguir(), "você deixou de seguir");
        igual(List.of("bruno"), diff.comecaramASeguirDeVolta(), "passaram a retribuir");
        igual(List.of("carla"), diff.deixaramDeRetribuir(), "deixaram de retribuir");
        igual(List.of(), diff.aindaNaoRetribuem(), "ainda não retribuem");

        DiffResult primeiro = new DiffService().comparar(null, seguindoAtual, seguidoresAtuais);
        conferir(primeiro.primeiraAnalise(), "primeira análise");
        conferir(primeiro.novosSeguidores().isEmpty(), "primeira análise sem diff");

        Snapshot anteriorVazio = new Snapshot(
                2, Instant.parse("2026-02-01T00:00:00Z"), Instant.parse("2026-02-01T00:00:00Z"),
                "following.json", "followers.json", new LinkedHashSet<>(), new LinkedHashSet<>(), Map.of());
        DiffResult diffVazio = new DiffService().comparar(
                anteriorVazio, new LinkedHashSet<>(), new LinkedHashSet<>(List.of("ana")));
        igual(List.of("ana"), diffVazio.novosSeguidores(), "novo seguidor sobre lista vazia");
    }

    private static void testarHistorico() throws Exception {
        Path diretorio = Files.createTempDirectory("analyser-db");
        SqliteSnapshotRepository repositorio = new SqliteSnapshotRepository(diretorio.resolve("history.db"));
        repositorio.inicializar();

        Instant base = Instant.parse("2026-01-01T00:00:00Z");
        Map<String, String> exibicao = new LinkedHashMap<>();
        exibicao.put("ana", "Ana");
        exibicao.put("bruno", "Bruno");
        Snapshot primeiro = new Snapshot(
                0, base, base, "following.json", "followers_1.json",
                new LinkedHashSet<>(List.of("ana", "bruno")),
                new LinkedHashSet<>(List.of("ana")),
                exibicao);
        repositorio.inserir(primeiro);

        Optional<Snapshot> carregado = repositorio.buscarUltimo();
        conferir(carregado.isPresent(), "snapshot carregado");
        igual(List.of("ana", "bruno"), List.copyOf(carregado.get().seguindo()), "ordem salva");
        igual("Bruno", carregado.get().exibicao().get("bruno"), "exibição salva");

        Instant checado = base.plusSeconds(30);
        repositorio.atualizarChecagem(carregado.get().id(), checado, "f.json", "s.json");
        conferir(repositorio.contar() == 1, "checagem não cria snapshot");
        igual(checado, repositorio.buscarUltimo().orElseThrow().checadoEm(), "data da checagem");

        for (int i = 1; i <= 50; i++) {
            LinkedHashSet<String> usuarios = new LinkedHashSet<>(List.of("u" + i));
            repositorio.inserir(new Snapshot(
                    0, base.plusSeconds(i), base.plusSeconds(i), "f.json", "s.json",
                    usuarios, usuarios, Map.of()));
        }
        conferir(repositorio.contar() == 50, "retenção de 50");
        igual("u50", repositorio.buscarUltimo().orElseThrow().seguindo().iterator().next(), "último snapshot");

        repositorio.limpar();
        conferir(repositorio.contar() == 0, "limpeza do histórico");

        Instant vazioEm = base.plusSeconds(200);
        repositorio.inserir(new Snapshot(
                0, vazioEm, vazioEm, "f.json", "s.json",
                new LinkedHashSet<>(), new LinkedHashSet<>(), Map.of()));
        Snapshot vazio = repositorio.buscarUltimo().orElseThrow();
        conferir(vazio.seguindo().isEmpty() && vazio.seguidores().isEmpty(), "snapshot vazio salvo");
        conferir(repositorio.contar() == 1, "snapshot vazio contabilizado");
        repositorio.limpar();
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static void igual(Object esperado, Object atual, String mensagem) {
        if (!Objects.equals(esperado, atual)) {
            throw new AssertionError(mensagem + " | esperado: " + esperado + " | obtido: " + atual);
        }
    }
}
