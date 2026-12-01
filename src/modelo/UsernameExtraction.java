package modelo;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;

public final class UsernameExtraction {
    private final LinkedHashSet<String> principal = new LinkedHashSet<>();
    private final LinkedHashSet<String> alternativo = new LinkedHashSet<>();
    private final Map<String, String> exibicao = new LinkedHashMap<>();

    void adicionar(String bruto, boolean primario) {
        String normalizado = Username.normalizar(bruto);
        if (normalizado == null) {
            return;
        }
        if (primario) {
            principal.add(normalizado);
        } else {
            alternativo.add(normalizado);
        }
        exibicao.putIfAbsent(normalizado, Username.exibicao(bruto));
    }

    public LinkedHashSet<String> usuarios() {
        return principal.isEmpty() ? alternativo : principal;
    }

    public Map<String, String> exibicao() {
        return Map.copyOf(exibicao);
    }

    public String exibicao(String usuario) {
        return exibicao.getOrDefault(usuario, usuario);
    }
}
