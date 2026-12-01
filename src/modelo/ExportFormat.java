package modelo;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public enum ExportFormat {
    JSON,
    HTML,
    DESCONHECIDO;

    public static ExportFormat detectar(Path caminho) throws ExportException {
        String nome = caminho.getFileName().toString().toLowerCase(Locale.ROOT);
        if (nome.endsWith(".json")) {
            return JSON;
        }
        if (nome.endsWith(".html") || nome.endsWith(".htm")) {
            return HTML;
        }
        try (BufferedReader leitor = Files.newBufferedReader(caminho, StandardCharsets.UTF_8)) {
            StringBuilder inicio = new StringBuilder();
            int caractere;
            while ((caractere = leitor.read()) != -1 && inicio.length() < 2048) {
                inicio.append((char) caractere);
            }
            String trecho = inicio.toString().trim().toLowerCase(Locale.ROOT);
            if (trecho.startsWith("{") || trecho.startsWith("[")) {
                return JSON;
            }
            if (trecho.startsWith("<!doctype") || trecho.contains("<html") || trecho.contains("<a ")) {
                return HTML;
            }
        } catch (IOException e) {
            throw new ExportException("Não foi possível ler o arquivo: " + caminho.getFileName(), e);
        }
        return DESCONHECIDO;
    }
}
