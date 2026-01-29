package panel;

import defaults.User;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;

public class ProfileCardPanel extends JPanel {

    private final JLabel vornameVal = valueLabel();
    private final JLabel nachnameVal = valueLabel();
    private final JLabel adresseVal  = valueLabel();
    private final JLabel geburtVal   = valueLabel();
    private final JLabel fsVal       = valueLabel();
    private final JLabel emailVal    = valueLabel();

    private final JButton editBtn = new JButton("Profil bearbeiten");
    private final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private User user;

    public ProfileCardPanel(User user, Runnable onEditClicked) {
        this.user = user;

        // Außen-Layout: Karte mittig
        setLayout(new GridBagLayout());
        setBackground(new Color(30, 30, 30));

        // Karte
        JPanel card = new JPanel();
        card.setBackground(new Color(43, 43, 43));
        card.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        card.setPreferredSize(new Dimension(700, 540));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Titel
        JLabel title = new JLabel("Mein Profil");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setForeground(new Color(230, 230, 230));
        title.setFont(new Font("Arial", Font.BOLD, 22));
        card.add(title);
        card.add(Box.createVerticalStrut(14));
        card.add(makeSeparator());

        // Avatar
        JLabel avatar = new JLabel();
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        avatar.setBorder(BorderFactory.createEmptyBorder(18, 0, 8, 0));
        try {
            URL url = new URL("https://www.windows-faq.de/wp-content/uploads/2022/09/user.png");
            Image img = ImageIO.read(url).getScaledInstance(120, 120, Image.SCALE_SMOOTH);
            avatar.setIcon(new ImageIcon(img));
        } catch (IOException ignored) {
            avatar.setPreferredSize(new Dimension(120, 120));
            avatar.setOpaque(true);
            avatar.setBackground(new Color(55,55,55));
        }
        card.add(avatar);
        card.add(Box.createVerticalStrut(12));

        // Zweispaltiges Grid
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;

        int y = 0;
        addRow(grid, c, y++, "Vorname",      vornameVal);
        addRow(grid, c, y++, "Nachname",     nachnameVal);
        addRow(grid, c, y++, "Adresse",      adresseVal);
        addRow(grid, c, y++, "Geburtstag",   geburtVal);
        addRow(grid, c, y++, "Führerschein", fsVal);
        addRow(grid, c, y++, "E-Mail",       emailVal);

        // Stretch-Füller
        c.gridx = 0; c.gridy = y; c.gridwidth = 2; c.weighty = 1;
        grid.add(Box.createVerticalGlue(), c);

        card.add(grid);
        card.add(Box.createVerticalStrut(18));
        card.add(makeSeparator());
        card.add(Box.createVerticalStrut(16));

        // Bearbeiten-Button
        editBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        editBtn.setBackground(new Color(37, 37, 37));
        editBtn.setForeground(Color.WHITE);
        editBtn.setFocusPainted(false);
        editBtn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        editBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (onEditClicked != null) editBtn.addActionListener(e -> onEditClicked.run());
        card.add(editBtn);

        // Karte einhängen
        add(card, new GridBagConstraints());

        // Werte setzen
        applyUser();
    }

    public void refresh(User user) {
        this.user = user;
        applyUser();
        revalidate();
        repaint();
    }

    // ===== helpers =====
    private void applyUser() {
        vornameVal.setText(nonNull(user.getVorname()));
        nachnameVal.setText(nonNull(user.getName()));
        adresseVal.setText(nonNull(user.getAdresse()));
        geburtVal.setText(user.getGeburtstag() != null ? user.getGeburtstag().format(DF) : "-");
        fsVal.setText(nonNull(user.getFuehrerscheininformation()));
        emailVal.setText(nonNull(user.getEmail()));
        emailVal.setToolTipText(user.getEmail()); // falls abgeschnitten
    }

    private static void addRow(JPanel grid, GridBagConstraints base, int y, String label, JLabel value) {
        GridBagConstraints c = (GridBagConstraints) base.clone();

        // linkes Label
        c.gridx = 0; c.gridy = y;
        c.weightx = 0.0;
        grid.add(fieldLabel(label), c);

        // rechter Wert (nimmt restliche Breite)
        c.gridx = 1;
        c.weightx = 1.0;
        grid.add(value, c);
    }

    private static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text + ":");
        l.setFont(new Font("Arial", Font.BOLD, 13));
        l.setForeground(new Color(190, 190, 190));
        return l;
    }

    private static JLabel valueLabel() {
        JLabel l = new JLabel("-");
        l.setFont(new Font("Arial", Font.PLAIN, 15));
        l.setForeground(new Color(235, 235, 235));
        return l;
    }

    private static JComponent makeSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(70, 70, 70));
        sep.setBackground(new Color(70, 70, 70));
        return sep;
    }

    private static String nonNull(String s) { return (s == null || s.isBlank()) ? "-" : s; }
}
