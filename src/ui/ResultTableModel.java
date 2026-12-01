package ui;

import java.util.List;
import javax.swing.table.AbstractTableModel;

public final class ResultTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private final String[] colunas = {"Usuário", "Situação"};
    private transient List<ResultItem> itens = List.of();

    public void definir(List<ResultItem> novosItens) {
        itens = List.copyOf(novosItens);
        fireTableDataChanged();
    }

    public List<ResultItem> itens() {
        return itens;
    }

    @Override
    public int getRowCount() {
        return itens.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return colunas[coluna];
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        ResultItem item = itens.get(linha);
        return coluna == 0 ? item.usuario() : item.situacao();
    }
}
