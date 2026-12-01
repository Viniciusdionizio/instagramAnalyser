package modelo;

import java.awt.*;
import javax.swing.*;

@SuppressWarnings("this-escape")
public class Screen extends JFrame{
    private static final long serialVersionUID = 1L;

    int frameWidth;
    int frameHeight;

    public Screen(int frameWidth, int frameHeight) {
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;

        setTitle("Instagram Analyzer");
        setSize(frameWidth,frameHeight);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(Color.darkGray);
        setLocationRelativeTo(null);
        setLayout(null);

        JButton jButton = new JButton();
        jButton.setBounds((frameWidth/2) - 100, (frameHeight/3) - 60,200,60);
        add(jButton);

        jButton.addActionListener(e -> {
            System.out.println("a");});
        setVisible(true);
    }
}