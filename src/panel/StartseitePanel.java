package panel;

import defaults.Fahrzeug;
import datenbank.ZugriffFuhrpark;
import service.MietvertragService;
import ui.FahrzeugKarte;
import ui.KundenUIElternController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class StartseitePanel extends JPanel {

    private final MietvertragService mietvertragService;
    private final ZugriffFuhrpark fuhrparkZugriff;
    private final JTextField startDatumFeld;
    private final JTextField endDatumFeld;
    private final JPanel fahrzeugListePanel;
    private final KundenUIElternController controller;
    private static final DateTimeFormatter KUNDEN_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public StartseitePanel(MietvertragService mietvertragService, ZugriffFuhrpark fuhrparkZugriff, KundenUIElternController controller) {
        this.mietvertragService = mietvertragService;
        this.fuhrparkZugriff = fuhrparkZugriff;
        this.controller = controller;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(37, 37, 37));

        // --- Datums-Panel (Eingabe oben) ---
        JPanel datumsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datumsPanel.setBackground(new Color(37, 37, 37));

        JLabel lblStart = new JLabel("Startdatum (TT.MM.JJJJ):");
        lblStart.setForeground(Color.WHITE);
        JLabel lblEnde = new JLabel("Enddatum (TT.MM.JJJJ):");
        lblEnde.setForeground(Color.WHITE);

        startDatumFeld = new JTextField(10);
        styleDarkField(startDatumFeld);

        endDatumFeld = new JTextField(10);
        styleDarkField(endDatumFeld);

        JButton anzeigenBtn = new JButton("Verfügbare Fahrzeuge anzeigen");
        styleDarkButton(anzeigenBtn);

        datumsPanel.add(lblStart);
        datumsPanel.add(startDatumFeld);
        datumsPanel.add(lblEnde);
        datumsPanel.add(endDatumFeld);
        datumsPanel.add(anzeigenBtn);

        // --- Fahrzeugliste Panel ---
        fahrzeugListePanel = new JPanel();
        fahrzeugListePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 30));
        fahrzeugListePanel.setBackground(new Color(37, 37, 37));

        JScrollPane scrollPane = new JScrollPane(fahrzeugListePanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(37, 37, 37));

        add(datumsPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        anzeigenBtn.addActionListener(this::ladeVerfuegbareFahrzeuge);
    }

    // ---- Styles ----
    private void styleDarkField(JTextField field) {
        field.setBackground(new Color(44, 44, 44));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    private void styleDarkButton(JButton button) {
        button.setBackground(new Color(44, 44, 44));
        button.setForeground(new Color(220, 220, 220));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ---- Hauptlogik: Fahrzeuge laden ----
    private void ladeVerfuegbareFahrzeuge(ActionEvent e) {
        try {
            LocalDate start = LocalDate.parse(startDatumFeld.getText().trim(), KUNDEN_FORMAT);
            LocalDate ende = LocalDate.parse(endDatumFeld.getText().trim(), KUNDEN_FORMAT);

            if (!istDatumGueltig(start, ende)) {
                JOptionPane.showMessageDialog(this, "Ungültige Datumsangabe. Das Startdatum darf nicht in der Vergangenheit liegen, und das Enddatum muss nach dem Startdatum liegen.");
                return;
            }

            List<Fahrzeug> alleFahrzeuge = fuhrparkZugriff.getAlleFahrzeuge();

            fahrzeugListePanel.removeAll();
            int count = 0;
            for (Fahrzeug f : alleFahrzeuge) {
                if (mietvertragService.pruefeFahrzeugVerfuegbar(f.getId(), start, ende)) {
                    FahrzeugKarte karte = new FahrzeugKarte(f, () -> controller.zeigeFahrzeugDetails(f, start, ende));
                    fahrzeugListePanel.add(karte);
                    count++;
                }
            }
            fahrzeugListePanel.revalidate();
            fahrzeugListePanel.repaint();

            if (count == 0) {
                JOptionPane.showMessageDialog(this, "Keine Fahrzeuge im gewählten Zeitraum verfügbar.");
            }

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Bitte gültige Daten im Format TT.MM.JJJJ eingeben.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Fehler beim Laden der Fahrzeuge: " + ex.getMessage());
        }
    }

    // ---- Gültigkeit prüfen ----
    private boolean istDatumGueltig(LocalDate start, LocalDate ende) {
        LocalDate heute = LocalDate.now();
        if (start == null || ende == null) return false;
        if (start.isBefore(heute)) return false;
        if (ende.isBefore(start)) return false;
        return true;
    }
}
