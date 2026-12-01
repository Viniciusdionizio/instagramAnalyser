package ui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import modelo.ExportKind;

public final class FileAssignment {
    private final Path seguindoAtual;
    private final Path seguidoresAtual;
    private final Map<ExportKind, Path> novos = new LinkedHashMap<>();
    private final List<String> avisos = new ArrayList<>();

    public FileAssignment(Path seguindoAtual, Path seguidoresAtual) {
        this.seguindoAtual = seguindoAtual;
        this.seguidoresAtual = seguidoresAtual;
    }

    public void registrar(ExportKind tipo, Path caminho) {
        if (novos.containsKey(tipo)) {
            avisos.add("Já existe arquivo de " + tipo.rotulo().toLowerCase() + ". O novo arquivo foi ignorado.");
            return;
        }
        novos.put(tipo, caminho);
    }

    public Path seguindo() {
        return novos.getOrDefault(ExportKind.SEGUINDO, seguindoAtual);
    }

    public Path seguidores() {
        return novos.getOrDefault(ExportKind.SEGUIDORES, seguidoresAtual);
    }

    public boolean temConflito() {
        Path seguindo = seguindo();
        Path seguidores = seguidores();
        return seguindo != null && seguidores != null && seguindo.equals(seguidores);
    }

    public boolean completo() {
        return seguindo() != null && seguidores() != null;
    }

    public Map<ExportKind, Path> novos() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(novos));
    }

    public List<String> avisos() {
        return List.copyOf(avisos);
    }
}
