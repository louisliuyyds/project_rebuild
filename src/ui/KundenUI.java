package ui;

import adapter.ZugriffExtrasAdapter;
import adapter.ZugriffFahrzeugAdapter;
import adapter.ZugriffUserAdapter;
import adapter.ZugriffVertraegeAdapter;
import datenbank.ZugriffFuhrpark;
import datenbank.ZugriffVertraege;
import defaults.Extras;
import defaults.Fahrzeug;
import defaults.Mietvertrag;
import defaults.User;
import panel.BuchungsUebersichtPanel;
import panel.FahrzeugDetailsPanel;
import panel.ProfileCardPanel;
import panel.StartseitePanel;
import service.MietvertragService;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class KundenUI extends JFrame implements KundenUIElternController {

    private final CardLayout cardLayout;
    private final JPanel cards;
    private final MietvertragService mietvertragService;
    private final ZugriffFahrzeugAdapter fahrzeugAdapter;
    private final ZugriffVertraegeAdapter vertragAdapter;
    private final ZugriffFuhrpark fuhrparkZugriff;
    private final ZugriffExtrasAdapter extrasAdapter;
    private final ZugriffUserAdapter userAdapter;
    private final User user;

    private StartseitePanel startseitePanel;
    private ProfileCardPanel profilPanel;

    public static void start(User user) {
        SwingUtilities.invokeLater(() -> {
            KundenUI ui = new KundenUI(user);
            ui.setVisible(true);
        });
    }

    public KundenUI(User user) {
        this.user = user;
        this.fahrzeugAdapter = new ZugriffFahrzeugAdapter();
        this.vertragAdapter = new ZugriffVertraegeAdapter();
        this.fuhrparkZugriff = new ZugriffFuhrpark();
        this.userAdapter = new ZugriffUserAdapter();
        this.extrasAdapter = new ZugriffExtrasAdapter();
        this.mietvertragService = new MietvertragService(new ZugriffVertraege(), fuhrparkZugriff);

        setTitle("Kundenportal – " + user.getVorname());
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel sidebar = createSidebar();

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        startseitePanel = new StartseitePanel(mietvertragService, fuhrparkZugriff, this);
        // >>> ProfileCardPanel wird verwendet
        profilPanel = new ProfileCardPanel(user, this::showEditProfilDialog);

        cards.add(startseitePanel, "home");
        cards.add(profilPanel, "profil");
        cards.add(buildBuchungenPanel(user), "buchungen");

        add(sidebar, BorderLayout.WEST);
        add(cards, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBackground(new Color(37, 37, 37));
        sidebar.setForeground(new Color(204, 204, 204));

        sidebar.add(Box.createVerticalStrut(10));
        try {
            URL url = new URL("https://www.borgmann-krefeld.de/fileadmin/allgemein/logos/teaser-logo-rent-a-car-borgmann-krefeld.png");
            Image image = ImageIO.read(url);
            Image scaled = image.getScaledInstance(150, 100, Image.SCALE_SMOOTH);
            JLabel imagelabel = new JLabel(new ImageIcon(scaled));
            imagelabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(imagelabel);
        } catch (IOException e) {
            e.printStackTrace();
        }

        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(createSidebarButton("Startseite", e -> cardLayout.show(cards, "home")));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createSidebarButton("Profil", e -> cardLayout.show(cards, "profil")));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createSidebarButton("Meine Buchungen", e -> {
            // Beim Öffnen neu aufbauen (damit Stornos/Neue Buchungen sichtbar sind)
            cards.remove(cards.getComponent(2));
            cards.add(buildBuchungenPanel(user), "buchungen");
            cardLayout.show(cards, "buchungen");
        }));

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = createSidebarButton("Abmelden", e -> {
            KundenUI.this.dispose();
            SwingUtilities.invokeLater(() -> new StartUI().setVisible(true));
        });
        sidebar.add(logoutButton);

        return sidebar;
    }

    private JButton createSidebarButton(String title, java.awt.event.ActionListener onClick) {
        JButton button = new JButton(title);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBackground(new Color(37, 37, 37));
        button.setForeground(new Color(204, 204, 204));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 0));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(onClick);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(44, 44, 44));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(37, 37, 37));
            }
        });
        return button;
    }

 // ---------- Profil bearbeiten Dialog ----------
    private void showEditProfilDialog() {
        JTextField vornameField      = new JTextField(user.getVorname());
        JTextField nachnameField     = new JTextField(user.getName());
        JTextField adresseField      = new JTextField(user.getAdresse());
        JTextField emailField        = new JTextField(user.getEmail());
        JTextField fuehrerscheinField= new JTextField(user.getFuehrerscheininformation());
        JPasswordField newPwField    = new JPasswordField();
        JPasswordField confirmPwField= new JPasswordField();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(44,44,44));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.fill = GridBagConstraints.HORIZONTAL;

        int y=0;
        c.gridx=0; c.gridy=y; form.add(label("Vorname"), c);         c.gridx=1; form.add(vornameField, c); y++;
        c.gridx=0; c.gridy=y; form.add(label("Nachname"), c);        c.gridx=1; form.add(nachnameField, c); y++;
        c.gridx=0; c.gridy=y; form.add(label("Adresse"), c);         c.gridx=1; form.add(adresseField, c); y++;
        c.gridx=0; c.gridy=y; form.add(label("E-Mail"), c);          c.gridx=1; form.add(emailField, c); y++;
        c.gridx=0; c.gridy=y; form.add(label("Führerschein"), c);    c.gridx=1; form.add(fuehrerscheinField, c); y++;
        c.gridx=0; c.gridy=y; form.add(label("Neues Passwort (optional)"), c); c.gridx=1; form.add(newPwField, c); y++;
        c.gridx=0; c.gridy=y; form.add(label("Passwort bestätigen"), c); c.gridx=1; form.add(confirmPwField, c);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Profil bearbeiten", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) return;

        String newPw = new String(newPwField.getPassword()).trim();
        String confPw= new String(confirmPwField.getPassword()).trim();
        if (!newPw.isEmpty() || !confPw.isEmpty()) {
            if (!newPw.equals(confPw)) {
                JOptionPane.showMessageDialog(this, "Die Passwörter stimmen nicht überein.", "Fehler", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // TODO: hier hashen, falls nötig
            user.setPassworthash(newPw);
        }

        user.setVorname(vornameField.getText().trim());
        user.setName(nachnameField.getText().trim());
        user.setAdresse(adresseField.getText().trim());
        user.setEmail(emailField.getText().trim());
        user.setFuehrerscheininformation(fuehrerscheinField.getText().trim());

        // Update in DB
        userAdapter.update(user);

        // Profilkarte updaten
        profilPanel.refresh(user);

        JOptionPane.showMessageDialog(this, "Profil erfolgreich aktualisiert.", "Erfolg", JOptionPane.INFORMATION_MESSAGE);
    }


    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(220,220,220));
        return l;
    }

    private JPanel buildBuchungenPanel(User user) {
        int userId = user.getId();
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.DARK_GRAY);
        listPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel headline = new JLabel("Meine Buchungen");
        headline.setFont(new Font("Arial", Font.BOLD, 18));
        headline.setForeground(Color.LIGHT_GRAY);
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);
        listPanel.add(headline);
        listPanel.add(Box.createVerticalStrut(20));

        List<Mietvertrag> vertraege = vertragAdapter.getVertraegeByUser(userId);

        if (vertraege.isEmpty()) {
            JLabel noBookings = new JLabel("Keine Buchungen gefunden.");
            noBookings.setForeground(Color.GRAY);
            noBookings.setFont(new Font("Arial", Font.ITALIC, 14));
            noBookings.setAlignmentX(Component.LEFT_ALIGNMENT);
            listPanel.add(noBookings);
        } else {
            for (Mietvertrag v : vertraege) {
                JPanel itemPanel = new JPanel(new BorderLayout());
                itemPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                itemPanel.setBackground(new Color(44, 44, 44));

                String extrasString = "-";
                if (v.getExtrasList() != null && !v.getExtrasList().isEmpty()) {
                    extrasString = v.getExtrasList().stream()
                            .map(Extras::getBezeichnung)
                            .collect(Collectors.joining(", "));
                }

                String fahrzeugMarke = (v.getFahrzeug() != null) ? v.getFahrzeug().getMarke() : "(Fahrzeug unbekannt)";
                String fahrzeugModell = (v.getFahrzeug() != null) ? v.getFahrzeug().getModell() : "";

                String start = v.getStartdatum() != null ? v.getStartdatum().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) : "-";
                String ende  = v.getEnddatum() != null ? v.getEnddatum().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) : "-";

                String labelText = String.format(
                        "<html><b>%s %s</b><br/>Zeitraum: %s – %s<br/>Extras: %s<br/>Preis: %.2f €</html>",
                        fahrzeugMarke, fahrzeugModell, start, ende, extrasString, v.getGesamtpreis()
                );

                JLabel label = new JLabel(labelText);
                label.setForeground(new Color(204, 204, 204));

                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                buttonPanel.setBackground(new Color(44, 44, 44));

                JButton detailsBtn = new JButton("Details anzeigen");
                JButton stornierenBtn = new JButton("Stornieren");

                detailsBtn.setBackground(new Color(60, 63, 65));
                detailsBtn.setForeground(new Color(220, 220, 220));
                detailsBtn.setFont(new Font("Arial", Font.PLAIN, 12));
                stornierenBtn.setBackground(new Color(60, 63, 65));
                stornierenBtn.setForeground(new Color(220, 220, 220));
                stornierenBtn.setFont(new Font("Arial", Font.PLAIN, 12));

                detailsBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, v.toString(), "Details", JOptionPane.INFORMATION_MESSAGE));
                stornierenBtn.addActionListener(e -> {
                    int bestaetigung = JOptionPane.showConfirmDialog(
                            this,
                            "Möchten Sie diese Buchung wirklich stornieren?",
                            "Buchung stornieren",
                            JOptionPane.OK_CANCEL_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );
                    if (bestaetigung == JOptionPane.OK_OPTION) {
                        vertragAdapter.delete(v.getId());
                        JOptionPane.showMessageDialog(
                                this,
                                "Buchung wurde erfolgreich storniert.",
                                "Erfolg",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        cards.remove(cards.getComponent(2));
                        cards.add(buildBuchungenPanel(user), "buchungen");
                        cardLayout.show(cards, "buchungen");
                    }
                });

                buttonPanel.add(detailsBtn);
                buttonPanel.add(stornierenBtn);

                itemPanel.add(label, BorderLayout.CENTER);
                itemPanel.add(buttonPanel, BorderLayout.EAST);

                listPanel.add(itemPanel);
                listPanel.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.DARK_GRAY);
        wrapper.add(scrollPane, BorderLayout.CENTER);
        return wrapper;
    }

    @Override
    public void zeigeFahrzeugDetails(Fahrzeug fahrzeug, LocalDate start, LocalDate ende) {
        JFrame detailFrame = new JFrame("Fahrzeugdetails");
        detailFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        detailFrame.setSize(800, 600);
        detailFrame.setLocationRelativeTo(this);

        FahrzeugDetailsPanel detailsPanel = new FahrzeugDetailsPanel(
                fahrzeug, start, ende, user, vertragAdapter, this
        );
        detailFrame.setContentPane(detailsPanel);

        detailFrame.setVisible(true);
    }

    public void zeigeBuchungsUebersicht(User user, Fahrzeug fahrzeug, LocalDate start, LocalDate ende, Extras versicherung, List<Extras> zubehoer, double gesamtpreis) {
        JFrame uebersichtFrame = new JFrame("Buchungsübersicht");
        uebersichtFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        uebersichtFrame.setSize(500, 600);
        uebersichtFrame.setLocationRelativeTo(this);

        BuchungsUebersichtPanel panel = new BuchungsUebersichtPanel(
                user, fahrzeug, start, ende, versicherung, zubehoer, gesamtpreis, mietvertragService, () -> {
                    Mietvertrag vertrag = new Mietvertrag(
                            0, user.getId(), fahrzeug.getId(), start, ende, gesamtpreis
                    );
                    vertrag.setFahrzeug(fahrzeug);
                    List<Extras> extrasList = new java.util.ArrayList<>();
                    if (versicherung != null) extrasList.add(versicherung);
                    if (zubehoer != null) extrasList.addAll(zubehoer);
                    vertrag.setExtrasList(extrasList);

                    vertragAdapter.add(vertrag);

                    JOptionPane.showMessageDialog(uebersichtFrame, "Buchung erfolgreich!", "Erfolg", JOptionPane.INFORMATION_MESSAGE);
                    uebersichtFrame.dispose();
                }
        );

        uebersichtFrame.setContentPane(panel);
        uebersichtFrame.setVisible(true);
    }

    @Override
    public void zeigeZubehoerAuswahl(Fahrzeug fahrzeug, Extras versicherung, LocalDate startDatum, LocalDate endDatum) {
        // Nicht genutzt
    }
}
