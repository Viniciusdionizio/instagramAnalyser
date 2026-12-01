package modelo;

import java.nio.file.Path;
import java.util.Locale;

public enum ExportKind {
    SEGUINDO,
    SEGUIDORES;

    public static ExportKind detectar(Path caminho) {
        String nome = caminho.getFileName().toString().toLowerCase(Locale.ROOT);
        if (nome.contains("following") || nome.contains("seguindo")) {
            return SEGUINDO;
        }
        if (nome.contains("follower") || nome.contains("seguidor")) {
            return SEGUIDORES;
        }
        return null;
    }

    public String rotulo() {
        return this == SEGUINDO ? "Seguindo" : "Seguidores";
    }
}
