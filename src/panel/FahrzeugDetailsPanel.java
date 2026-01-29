package panel;

import adapter.ZugriffExtrasAdapter;
import adapter.ZugriffVertraegeAdapter;
import defaults.Extras;
import defaults.Fahrzeug;
import defaults.User;
import ui.KundenUIElternController;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class FahrzeugDetailsPanel extends JPanel {
    private final Fahrzeug fahrzeug;
    private final LocalDate startDatum;
    private final LocalDate endDatum;
    private final User user;
    private final ZugriffVertraegeAdapter vertragAdapter;
    private final KundenUIElternController controller;

    private final JComboBox<Extras> versicherungsComboBox;
    private final JList<Extras> zubehoerList;

    public FahrzeugDetailsPanel(
            Fahrzeug fahrzeug,
            LocalDate startDatum,
            LocalDate endDatum,
            User user,
            ZugriffVertraegeAdapter vertragAdapter,
            KundenUIElternController controller
    ) {
        this.fahrzeug = fahrzeug;
        this.startDatum = startDatum;
        this.endDatum = endDatum;
        this.user = user;
        this.vertragAdapter = vertragAdapter;
        this.controller = controller;

        setLayout(new BorderLayout());
        setBackground(new Color(40, 40, 40));

        // Bild oben zentriert
        JLabel bildLabel = new JLabel();
        bildLabel.setHorizontalAlignment(SwingConstants.CENTER);
        try {
            URL url = new URL(fahrzeug.getUrl());
            ImageIcon icon = new ImageIcon(url);
            Image scaled = icon.getImage().getScaledInstance(500, 250, Image.SCALE_SMOOTH);
            bildLabel.setIcon(new ImageIcon(scaled));
        } catch (Exception e) {
            bildLabel.setText("Kein Bild verfügbar");
            bildLabel.setForeground(Color.LIGHT_GRAY);
        }
        add(bildLabel, BorderLayout.NORTH);

        // Details und Auswahl (zentral, aber alles linksbündig)
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(new Color(40, 40, 40));
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Details (links)
        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setBackground(new Color(55, 55, 55));
        info.setForeground(Color.WHITE);
        info.setFont(new Font("Arial", Font.PLAIN, 16));
        info.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        info.setText(
                "Kategorie: "+fahrzeug.getKategorie()+"\n" +
        		"Marke: " + fahrzeug.getMarke() + "\n" +
                "Modell: " + fahrzeug.getModell() + "\n" +
                String.format("Preis/Tag: %.2f€\n", fahrzeug.getPreis()) +
                "Anzahl Sitze: "+ fahrzeug.getAnzahlSitze()+"\n" +
                "Getriebe: " + fahrzeug.getGetriebe()+"\n" +
                "Treibstoff: "+ fahrzeug.getTreibstoff() +"\n" +
                "Reichweite: "+ fahrzeug.getReichweite()
        );
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(info);
        centerPanel.add(Box.createVerticalStrut(10));

        // Versicherungsauswahl
        List<Extras> versicherungen = new ZugriffExtrasAdapter().getByKategorie("Versicherung");
        versicherungsComboBox = new JComboBox<>(versicherungen.toArray(new Extras[0]));
        versicherungsComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Extras ex) {
                    setText(ex.getBezeichnung() + String.format(" (%.2f€)", ex.getPreis()));
                }
                return this;
            }
        });
        JLabel versicherungLabel = new JLabel("Versicherung auswählen:");
        versicherungLabel.setForeground(Color.LIGHT_GRAY);
        versicherungLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(versicherungLabel);
        versicherungsComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(versicherungsComboBox);
        centerPanel.add(Box.createVerticalStrut(10));

        // Zubehör-Auswahl (jetzt mit Mehrfachauswahl)
        List<Extras> zubehoer = new ZugriffExtrasAdapter().getByKategorie("Zubehör");
        zubehoerList = new JList<>(zubehoer.toArray(new Extras[0]));
        zubehoerList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        zubehoerList.setVisibleRowCount(Math.min(4, zubehoer.size()));
        zubehoerList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Extras ex) {
                    setText(ex.getBezeichnung() + String.format(" (%.2f€)", ex.getPreis()));
                }
                return this;
            }
        });
        JLabel zubehoerLabel = new JLabel("Zubehör auswählen (Mehrfachauswahl mit Strg/Ctrl):");
        zubehoerLabel.setForeground(Color.LIGHT_GRAY);
        zubehoerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(zubehoerLabel);

        JScrollPane zubehoerScrollPane = new JScrollPane(zubehoerList);
        zubehoerScrollPane.setPreferredSize(new Dimension(350, 60));
        zubehoerScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(zubehoerScrollPane);

        centerPanel.add(Box.createVerticalStrut(20));

        // Button
        JButton weiterButton = new JButton("Weiter zur Buchungsübersicht");
        weiterButton.setBackground(new Color(55, 55, 55));
        weiterButton.setForeground(Color.WHITE);
        weiterButton.setFont(new Font("Arial", Font.BOLD, 18));
        weiterButton.setFocusPainted(false);
        weiterButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        weiterButton.addActionListener(e -> {
            Extras versicherung = (Extras) versicherungsComboBox.getSelectedItem();
            List<Extras> selectedZubehoer = zubehoerList.getSelectedValuesList();

            // Berechnung Gesamtpreis (inkl. Versicherung und Zubehör)
            long tage = java.time.temporal.ChronoUnit.DAYS.between(startDatum, endDatum);
            if (tage == 0) tage = 1;
            double gesamtpreis = fahrzeug.getPreis() * tage;
            if (versicherung != null) gesamtpreis += versicherung.getPreis();
            for (Extras ex : selectedZubehoer) {
                gesamtpreis += ex.getPreis();
            }

            // Weiterleitung an Controller (KundenUI)
            controller.zeigeBuchungsUebersicht(
                user,
                fahrzeug,
                startDatum,
                endDatum,
                versicherung,
                selectedZubehoer,
                gesamtpreis
            );
        });

        centerPanel.add(weiterButton);
        add(centerPanel, BorderLayout.CENTER);
    }
}
