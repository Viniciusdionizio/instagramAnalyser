package modelo;

import java.util.LinkedHashSet;
import java.util.Set;

public final class Analyzer {

    public AnalysisResult analisar(Set<String> seguindo, Set<String> seguidores) {
        LinkedHashSet<String> naoReciprocos = new LinkedHashSet<>();
        for (String usuario : seguindo) {
            if (!seguidores.contains(usuario)) {
                naoReciprocos.add(usuario);
            }
        }
        int reciprocos = seguindo.size() - naoReciprocos.size();
        return new AnalysisResult(naoReciprocos, seguindo.size(), seguidores.size(), reciprocos);
    }
}
