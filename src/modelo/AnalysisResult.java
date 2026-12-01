package modelo;

import java.util.LinkedHashSet;

public record AnalysisResult(
        LinkedHashSet<String> naoReciprocos,
        int totalSeguindo,
        int totalSeguidores,
        int reciprocos) {
}
