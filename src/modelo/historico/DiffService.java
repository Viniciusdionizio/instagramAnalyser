package modelo.historico;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import modelo.Analyzer;

public final class DiffService {

    public DiffResult comparar(Snapshot anterior, Set<String> seguindoAtual, Set<String> seguidoresAtuais) {
        if (anterior == null) {
            return DiffResult.primeiro();
        }
        Analyzer analyzer = new Analyzer();
        LinkedHashSet<String> naoAnteriores = analyzer.analisar(anterior.seguindo(), anterior.seguidores()).naoReciprocos();
        LinkedHashSet<String> naoAtuais = analyzer.analisar(seguindoAtual, seguidoresAtuais).naoReciprocos();
        return new DiffResult(
                false,
                anterior.criadoEm(),
                lista(diferenca(seguidoresAtuais, anterior.seguidores())),
                lista(diferenca(anterior.seguidores(), seguidoresAtuais)),
                lista(diferenca(seguindoAtual, anterior.seguindo())),
                lista(diferenca(anterior.seguindo(), seguindoAtual)),
                lista(intersecao(seguidoresAtuais, naoAnteriores)),
                lista(intersecao(naoAtuais, anterior.seguidores())),
                lista(intersecao(naoAtuais, naoAnteriores)));
    }

    private static LinkedHashSet<String> diferenca(Set<String> atual, Set<String> anterior) {
        LinkedHashSet<String> resultado = new LinkedHashSet<>(atual);
        resultado.removeAll(anterior);
        return resultado;
    }

    private static LinkedHashSet<String> intersecao(Set<String> atual, Set<String> anterior) {
        LinkedHashSet<String> resultado = new LinkedHashSet<>(atual);
        resultado.retainAll(anterior);
        return resultado;
    }

    private static List<String> lista(Set<String> usuarios) {
        return List.copyOf(usuarios);
    }
}
