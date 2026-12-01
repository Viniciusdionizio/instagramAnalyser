package modelo.historico;

import java.time.Instant;
import java.util.Optional;

public interface SnapshotRepository {

    void inicializar() throws HistoryException;

    Optional<Snapshot> buscarUltimo() throws HistoryException;

    long inserir(Snapshot snapshot) throws HistoryException;

    void atualizarChecagem(long id, Instant checadoEm, String arquivoSeguindo, String arquivoSeguidores)
            throws HistoryException;

    void limpar() throws HistoryException;

    int contar() throws HistoryException;
}
