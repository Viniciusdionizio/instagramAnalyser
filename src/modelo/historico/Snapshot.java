package modelo.historico;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Map;

public record Snapshot(
        long id,
        Instant criadoEm,
        Instant checadoEm,
        String arquivoSeguindo,
        String arquivoSeguidores,
        LinkedHashSet<String> seguindo,
        LinkedHashSet<String> seguidores,
        Map<String, String> exibicao) {
}
