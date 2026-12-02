package modelo;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class UsernameExtractor {
    private static final Pattern JSON_HREF = Pattern.compile(
            "\"href\"\\s*:\\s*\"https?://(?:www\\.)?instagram\\.com/(?:_u/)?([A-Za-z0-9._]{1,30})/?");
    private static final Pattern JSON_VALUE = Pattern.compile("\"value\"\\s*:\\s*\"([A-Za-z0-9._]{1,30})\"");
    private static final Pattern JSON_TITLE = Pattern.compile("\"title\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern HTML_HREF = Pattern.compile(
            "href\\s*=\\s*([\"'])https?://(?:www\\.)?instagram\\.com/(?:_u/)?([A-Za-z0-9._]{1,30})/?\\1",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern HTML_ANCHOR = Pattern.compile(
            "<a\\b[^>]*>\\s*@?([A-Za-z0-9._]{1,30})\\s*</a>",
            Pattern.CASE_INSENSITIVE);

    private UsernameExtractor() {
    }

    public static UsernameExtraction extrair(Path caminho) throws ExportException {
        ExportFormat formato = ExportFormat.detectar(caminho);
        if (formato == ExportFormat.DESCONHECIDO) {
            throw new ExportException("Formato não reconhecido. Use .json ou .html.");
        }
        UsernameExtraction resultado = new UsernameExtraction();
        try (BufferedReader leitor = Files.newBufferedReader(caminho, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (formato == ExportFormat.JSON) {
                    coletar(JSON_HREF, linha, 1, resultado, true);
                    coletar(JSON_VALUE, linha, 1, resultado, true);
                    coletar(JSON_TITLE, linha, 1, resultado, false);
                } else {
                    coletar(HTML_HREF, linha, 2, resultado, true);
                    coletar(HTML_ANCHOR, linha, 1, resultado, false);
                }
            }
        } catch (IOException e) {
            throw new ExportException("Falha ao ler " + caminho.getFileName() + ": " + e.getMessage(), e);
        }
        return resultado;
    }

    private static void coletar(Pattern padrao, String linha, int grupo, UsernameExtraction destino, boolean primario) {
        Matcher matcher = padrao.matcher(linha);
        while (matcher.find()) {
            destino.adicionar(matcher.group(grupo), primario);
        }
    }
}
