package modelo;

import javax.swing.SwingUtilities;

import ui.AnalyzerFrame;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AnalyzerFrame().setVisible(true));
    }
}
