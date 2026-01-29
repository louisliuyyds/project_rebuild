package ui;

import defaults.Fahrzeug;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class FahrzeugKarte extends JPanel {

    public FahrzeugKarte(Fahrzeug fahrzeug, Runnable onClick) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(400, 350));
        setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70), 2));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBackground(new Color(37, 37, 37)); // Dunkler Hintergrund

        // Bild
        JLabel imageLabel = new JLabel();
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        try {
            URL url = new URL(fahrzeug.getUrl());
            ImageIcon icon = new ImageIcon(url);
            Image scaled = icon.getImage().getScaledInstance(360, 180, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaled));
        } catch (Exception e) {
            imageLabel.setText("Kein Bild");
            imageLabel.setForeground(Color.LIGHT_GRAY);
        }
        add(Box.createVerticalStrut(15));
        add(imageLabel);
        add(Box.createVerticalStrut(10));

        // Titel
        JLabel titel = new JLabel(fahrzeug.getMarke() + " " + fahrzeug.getModell(), SwingConstants.CENTER);
        titel.setForeground(Color.WHITE);
        titel.setFont(new Font("Arial", Font.BOLD, 22));
        titel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titel);

        add(Box.createVerticalStrut(10));

        // Preis
        JLabel preis = new JLabel("Preis/Tag: " + fahrzeug.getPreis() + "€", SwingConstants.CENTER);
        preis.setForeground(new Color(190, 190, 190));
        preis.setFont(new Font("Arial", Font.PLAIN, 16));
        preis.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(preis);

        add(Box.createVerticalGlue());

        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                onClick.run();
            }
        });
    }
}
