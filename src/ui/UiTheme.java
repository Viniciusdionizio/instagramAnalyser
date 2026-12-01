package ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

public final class UiTheme {
    public static final Color FUNDO = new Color(18, 22, 30);
    public static final Color PAINEL = new Color(27, 33, 43);
    public static final Color CARTAO = new Color(35, 43, 56);
    public static final Color BORDA = new Color(55, 66, 84);
    public static final Color TEXTO = new Color(235, 240, 247);
    public static final Color SUAVE = new Color(151, 164, 185);
    public static final Color DESTAQUE = new Color(94, 161, 255);
    public static final Color SUCESSO = new Color(75, 200, 139);
    public static final Color PERIGO = new Color(240, 112, 112);

    private UiTheme() {
    }

    public static void aplicar() {
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (Exception ignorado) {
            UIManager.put("Panel.background", FUNDO);
        }
        UIManager.put("Panel.background", FUNDO);
        UIManager.put("OptionPane.background", PAINEL);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("Button.background", DESTAQUE);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("TextField.background", CARTAO);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("Table.background", CARTAO);
        UIManager.put("Table.foreground", TEXTO);
        UIManager.put("Table.selectionBackground", DESTAQUE);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TabbedPane.background", PAINEL);
        UIManager.put("TabbedPane.foreground", TEXTO);
        UIManager.put("Label.foreground", TEXTO);
    }

    public static Font fonte(int estilo, int tamanho) {
        return new Font("SansSerif", estilo, tamanho);
    }
}
