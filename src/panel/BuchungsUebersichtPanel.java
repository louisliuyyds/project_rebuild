package panel;

import defaults.Extras;
import defaults.Fahrzeug;
import defaults.User;
import service.MietvertragService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class BuchungsUebersichtPanel extends JPanel {
    public BuchungsUebersichtPanel(
            User user,
            Fahrzeug fahrzeug,
            LocalDate start,
            LocalDate ende,
            Extras versicherung,
            List<Extras> zubehoer,
            double gesamtpreis,
            MietvertragService mietvertragService, // NEU!
            Runnable onBuchungBestaetigen
    ) {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        setBackground(new Color(40, 40, 40));

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(new Color(44, 44, 44));

        center.add(new JLabel("Bitte überprüfen Sie Ihre Buchungsdaten:"));
        center.add(Box.createVerticalStrut(15));
        center.add(makeDetailLabel("Fahrzeug:", fahrzeug.getMarke() + " " + fahrzeug.getModell()));
        center.add(makeDetailLabel("Zeitraum:", start + " bis " + ende));
        center.add(makeDetailLabel("Versicherung:", versicherung != null ? versicherung.getBezeichnung() : "Keine"));

        if ((zubehoer != null && !zubehoer.isEmpty())) {
            StringBuilder zubehörText = new StringBuilder();
            for (Extras extra : zubehoer) {
                zubehörText.append(extra.getBezeichnung()).append(", ");
            }
            if (zubehörText.length() > 2) zubehörText.setLength(zubehörText.length() - 2); // letztes Komma weg
            center.add(makeDetailLabel("Zubehör:", zubehörText.toString()));
        } else {
            center.add(makeDetailLabel("Zubehör:", "Kein Zubehör ausgewählt"));
        }

        center.add(makeDetailLabel("Gesamtpreis:", String.format("%.2f €", gesamtpreis)));

        JButton btnBestaetigen = new JButton("Buchung bestätigen");
        btnBestaetigen.setBackground(new Color(37, 37, 37));
        btnBestaetigen.setForeground(Color.WHITE);
        btnBestaetigen.setFocusPainted(false);

        btnBestaetigen.addActionListener(e -> {
            // === GESCHÄFTSREGELN PRÜFEN ===
            if (!mietvertragService.pruefeStartdatum(start)) {
                JOptionPane.showMessageDialog(this, "Das Startdatum darf nicht in der Vergangenheit liegen.", "Fehler", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!mietvertragService.pruefeMaxDauer(start, ende)) {
                JOptionPane.showMessageDialog(this, "Die maximale Mietdauer beträgt 14 Tage.", "Fehler", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!mietvertragService.pruefeKeineUeberschneidung(user.getId(), start, ende)) {
                JOptionPane.showMessageDialog(this, "Sie haben bereits eine Buchung im gewählten Zeitraum.", "Fehler", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!mietvertragService.pruefeFahrzeugVerfuegbar(fahrzeug.getId(), start, ende)) {
                JOptionPane.showMessageDialog(this, "Das Fahrzeug ist im gewünschten Zeitraum nicht verfügbar.", "Fehler", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Wenn alle Regeln erfüllt, dann Buchung speichern!
            onBuchungBestaetigen.run();
        });

        add(center, BorderLayout.CENTER);
        add(btnBestaetigen, BorderLayout.SOUTH);
    }

    private JPanel makeDetailLabel(String label, String value) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(new Color(44, 44, 44));
        JLabel l1 = new JLabel(label);
        l1.setForeground(new Color(204, 204, 204));
        l1.setFont(new Font("Arial", Font.BOLD, 13));
        JLabel l2 = new JLabel(value);
        l2.setForeground(Color.WHITE);
        panel.add(l1);
        panel.add(l2);
        return panel;
    }
}
