package modelo.historico;

import java.time.Instant;
import java.util.List;

public record DiffResult(
        boolean primeiraAnalise,
        Instant baseline,
        List<String> novosSeguidores,
        List<String> deixaramDeSeguirVoce,
        List<String> voceSeguiu,
        List<String> voceDeixouDeSeguir,
        List<String> comecaramASeguirDeVolta,
        List<String> deixaramDeRetribuir,
        List<String> aindaNaoRetribuem) {

    public DiffResult {
        novosSeguidores = List.copyOf(novosSeguidores);
        deixaramDeSeguirVoce = List.copyOf(deixaramDeSeguirVoce);
        voceSeguiu = List.copyOf(voceSeguiu);
        voceDeixouDeSeguir = List.copyOf(voceDeixouDeSeguir);
        comecaramASeguirDeVolta = List.copyOf(comecaramASeguirDeVolta);
        deixaramDeRetribuir = List.copyOf(deixaramDeRetribuir);
        aindaNaoRetribuem = List.copyOf(aindaNaoRetribuem);
    }

    public static DiffResult primeiro() {
        return new DiffResult(true, null, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }
}
