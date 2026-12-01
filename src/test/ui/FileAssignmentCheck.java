package ui;

import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

import modelo.ExportKind;

public final class FileAssignmentCheck {

    public static void main(String[] args) {
        testarDuplicataManual();
        testarConflitoSemAlterarEstado();
        testarConflitoComCardExistente();
        testarAtribuicaoValida();
        System.out.println("Testes de atribuição passaram.");
    }

    private static void testarDuplicataManual() {
        Path primeiro = Path.of("following.json");
        Path segundo = Path.of("outro.json");
        FileAssignment atribuicao = new FileAssignment(null, null);
        atribuicao.registrar(ExportKind.SEGUINDO, primeiro);
        atribuicao.registrar(ExportKind.SEGUINDO, segundo);
        igual(Map.of(ExportKind.SEGUINDO, primeiro), atribuicao.novos(), "duplicata manual ignorada");
        conferir(atribuicao.avisos().size() == 1, "aviso de duplicata");
    }

    private static void testarConflitoSemAlterarEstado() {
        Path arquivo = Path.of("mesmo.json");
        FileAssignment atribuicao = new FileAssignment(null, null);
        atribuicao.registrar(ExportKind.SEGUINDO, arquivo);
        atribuicao.registrar(ExportKind.SEGUIDORES, arquivo);
        conferir(atribuicao.temConflito(), "conflito detectado");
        conferir(atribuicao.novos().size() == 2, "conflito não altera atribuições");
    }

    private static void testarConflitoComCardExistente() {
        Path arquivo = Path.of("mesmo.json");
        FileAssignment atribuicao = new FileAssignment(arquivo, null);
        atribuicao.registrar(ExportKind.SEGUIDORES, arquivo);
        conferir(atribuicao.temConflito(), "conflito com card existente");
    }

    private static void testarAtribuicaoValida() {
        Path seguindo = Path.of("following.json");
        Path seguidores = Path.of("followers.json");
        FileAssignment atribuicao = new FileAssignment(null, seguidores);
        atribuicao.registrar(ExportKind.SEGUINDO, seguindo);
        conferir(atribuicao.completo(), "atribuição completa");
        conferir(!atribuicao.temConflito(), "sem conflito");
        igual(seguindo, atribuicao.seguindo(), "arquivo de seguindo");
        igual(seguidores, atribuicao.seguidores(), "arquivo de seguidores");
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static void igual(Object esperado, Object atual, String mensagem) {
        if (!Objects.equals(esperado, atual)) {
            throw new AssertionError(mensagem + " | esperado: " + esperado + " | obtido: " + atual);
        }
    }
}
