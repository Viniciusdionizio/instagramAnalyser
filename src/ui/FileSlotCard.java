package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;

import modelo.ExportKind;

public final class FileSlotCard extends JPanel {
    private static final long serialVersionUID = 1L;
    private final ExportKind tipo;
    private final JLabel detalhe;
    private final JLabel estado;
    private final transient Consumer<Path> aoEscolher;
    private transient Path caminho;
    private boolean destacado;

    public FileSlotCard(ExportKind tipo, Consumer<Path> aoEscolher) {
        this.tipo = tipo;
        this.aoEscolher = aoEscolher;
        setLayout(new BorderLayout(8, 8));
        setBackground(UiTheme.CARTAO);
        setBorder(BorderFactory.createLineBorder(UiTheme.BORDA, 2, true));
        setPreferredSize(new Dimension(270, 112));
        setMaximumSize(new Dimension(400, 130));

        JLabel titulo = new JLabel(tipo.rotulo());
        titulo.setFont(UiTheme.fonte(java.awt.Font.BOLD, 16));
        titulo.setForeground(UiTheme.TEXTO);
        detalhe = new JLabel("Nenhum arquivo selecionado");
        detalhe.setFont(UiTheme.fonte(java.awt.Font.PLAIN, 12));
        detalhe.setForeground(UiTheme.SUAVE);
        estado = new JLabel("Solte um arquivo aqui");
        estado.setFont(UiTheme.fonte(java.awt.Font.PLAIN, 12));
        estado.setForeground(UiTheme.DESTAQUE);

        JButton botao = new JButton("Escolher...");
        botao.addActionListener(e -> {
            Path escolhido = escolherArquivo();
            if (escolhido != null) {
                aoEscolher.accept(escolhido);
            }
        });

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(titulo, BorderLayout.NORTH);
        topo.add(detalhe, BorderLayout.SOUTH);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rodape.setOpaque(false);
        rodape.add(estado);
        rodape.add(Box.createHorizontalStrut(6));
        rodape.add(botao);

        add(topo, BorderLayout.NORTH);
        add(rodape, BorderLayout.SOUTH);
    }

    public Path caminho() {
        return caminho;
    }

    public void definir(Path novoCaminho) {
        this.caminho = novoCaminho;
        atualizarTexto();
    }

    public void destacar(boolean ativo) {
        if (this.destacado == ativo) {
            return;
        }
        this.destacado = ativo;
        setBackground(ativo ? UiTheme.CARTAO.brighter() : UiTheme.CARTAO);
        setBorder(BorderFactory.createLineBorder(ativo ? UiTheme.DESTAQUE : UiTheme.BORDA, 2, true));
        repaint();
    }

    private void atualizarTexto() {
        if (caminho == null) {
            detalhe.setText("Nenhum arquivo selecionado");
            estado.setText("Solte um arquivo aqui");
            estado.setForeground(UiTheme.DESTAQUE);
        } else {
            detalhe.setText(caminho.getFileName().toString());
            estado.setText("Pronto para analisar");
            estado.setForeground(UiTheme.SUCESSO);
        }
    }

    private Path escolherArquivo() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Selecionar arquivo de " + tipo.rotulo().toLowerCase());
        seletor.setFileFilter(new FileNameExtensionFilter("JSON ou HTML", "json", "html", "htm"));
        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return seletor.getSelectedFile().toPath();
    }
}
