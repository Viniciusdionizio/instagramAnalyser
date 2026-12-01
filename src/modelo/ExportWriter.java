package modelo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ExportWriter {

    private ExportWriter() {
    }

    public static void escrever(Path destino, List<String> usuarios) throws IOException {
        String nome = destino.getFileName().toString().toLowerCase(Locale.ROOT);
        List<String> linhas = new ArrayList<>();
        if (nome.endsWith(".csv")) {
            linhas.add("username");
            for (String usuario : usuarios) {
                linhas.add("\"" + usuario.replace("\"", "\"\"") + "\"");
            }
        } else {
            linhas.addAll(usuarios);
        }
        Files.write(destino, linhas, StandardCharsets.UTF_8);
    }
}
