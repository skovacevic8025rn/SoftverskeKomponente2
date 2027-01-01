package rs.raf.client;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.Map;

class LoginPanel extends JPanel {

    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);
    private final ApiClient api;

    LoginPanel(ApiClient api) {
        this.api = api;
        setLayout(new BorderLayout(24, 20));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel cards = new JPanel(new GridLayout(1, 3, 20, 0));
        cards.add(new Card("POPUSTI", "Do 15% za stalne vozače"));
        cards.add(new Card("GUME", "Slick za suvu, rain za mokru stazu"));
        cards.add(new Card("VOŽNJA", "Od 10 do 60 minuta"));

        add(new Hero(), BorderLayout.CENTER);
        add(cards, BorderLayout.SOUTH);
        add(form(), BorderLayout.EAST);
    }

    private JPanel form() {
        JButton login = Theme.button("PRIJAVI SE", Theme.RED);
        JButton register = Theme.button("REGISTRACIJA", Theme.GREY);
        JButton forgot = Theme.button("ZABORAVLJENA LOZINKA", Theme.GREY);
        JButton reset = Theme.button("IMAM KOD", Theme.GREY);

        JCheckBox showPassword = new JCheckBox("Prikaži lozinku");
        showPassword.setBackground(Theme.PANEL);

        char echoChar = password.getEchoChar();

        showPassword.addActionListener(e -> {
            if (showPassword.isSelected()) {
                password.setEchoChar((char) 0);
            } else {
                password.setEchoChar(echoChar);
            }
        });

        login.addActionListener(e -> login());
        register.addActionListener(e -> register());
        forgot.addActionListener(e -> forgot());
        reset.addActionListener(e -> reset());

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.setBackground(Theme.PANEL);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 0, 0, 0, Theme.RED),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)));

        for (Component c : new Component[]{Theme.label("Prijava", 28),
                new JLabel("Korisničko ime"), username,
                new JLabel("Lozinka"), password, showPassword,
                login, register, forgot, reset}) {
            form.add(c);
        }

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.add(form);
        return wrapper;
    }

    // kartica sa crvenom linijom i zaobljenim gornjim desnim uglom
    private static class Card extends JPanel {

        Card(String title, String text) {
            super(new GridLayout(0, 1, 0, 2));
            setBorder(BorderFactory.createEmptyBorder(16, 4, 12, 20));
            add(Theme.label(title, 20));
            JLabel description = new JLabel(text);
            description.setForeground(new Color(0xB9B9C6));
            add(description);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.RED);
            g.setStroke(new BasicStroke(3));
            int right = getWidth() - 3;
            g.drawLine(0, 2, right - 18, 2);
            g.drawArc(right - 36, 2, 36, 36, 0, 90);
            g.drawLine(right, 20, right, getHeight());
            g.dispose();
        }
    }

    private static class Hero extends JPanel {

        // slika: client/src/main/resources/hero.jpg
        private final URL url = LoginPanel.class.getResource("/hero.jpg");
        private final Image photo = url == null ? null : new ImageIcon(url).getImage();

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int w = getWidth();
            int h = getHeight();
            g.clip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 24, 24));

            if (photo != null) {
                double scale = Math.max((double) w / photo.getWidth(null), (double) h / photo.getHeight(null));
                int pw = (int) (photo.getWidth(null) * scale);
                int ph = (int) (photo.getHeight(null) * scale);
                g.drawImage(photo, (w - pw) / 2, (h - ph) / 2, pw, ph, this);
            } else {
                g.setPaint(new GradientPaint(0, 0, Theme.RED, w, h, Theme.BG));
                g.fillRect(0, 0, w, h);
            }
            g.setPaint(new GradientPaint(0, h * 0.3f, new Color(0, 0, 0, 0), 0, h, new Color(0, 0, 0, 235)));
            g.fillRect(0, 0, w, h);

            g.setFont(Theme.heavy(30));
            java.util.List<String> lines = wrap(
                    "If you no longer go for a gap that exists, you are no longer a racing driver.",
                    g.getFontMetrics(), w - 64);
            int lineHeight = g.getFontMetrics().getHeight();
            int y = h - 64 - (lines.size() - 1) * lineHeight;

            g.setColor(Theme.RED);
            g.fillRect(32, y - lineHeight - 10, 64, 6);
            g.setColor(Color.WHITE);
            for (String line : lines) {
                g.drawString(line, 32, y);
                y += lineHeight;
            }
            g.setFont(Theme.title(16));
            g.setColor(new Color(0xB9B9C6));
            g.drawString("Ayrton Senna", 32, h - 24);
            g.dispose();
        }

        private java.util.List<String> wrap(String text, FontMetrics metrics, int width) {
            java.util.List<String> lines = new java.util.ArrayList<>();
            String line = "";
            for (String word : text.split(" ")) {
                String next = line.isEmpty() ? word : line + " " + word;
                if (metrics.stringWidth(next) > width && !line.isEmpty()) {
                    lines.add(line);
                    line = word;
                } else {
                    line = next;
                }
            }
            lines.add(line);
            return lines;
        }
    }

    private void login() {
        String user = username.getText().trim();
        String pass = new String(password.getPassword());

        if (username.getText().trim().isEmpty() && password.getPassword().length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Unesite korisničko ime i lozinku.",
                    "Greška",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (user.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Unesite korisničko ime.",
                    "Greška",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (pass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Unesite lozinku.",
                    "Greška",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        api.call("/auth/login",
                Map.of("username", user, "password", pass),
                json -> {
                    api.token = api.field(json, "token");
                    api.call("/users/me", null, Main::showHome);
                });
    }

    private void register() {
        JTextField user = new JTextField();
        JTextField email = new JTextField();
        JTextField first = new JTextField();
        JTextField last = new JTextField();
        JPasswordField pass = new JPasswordField();

        Object[] fields = {"Korisničko ime", user, "Email", email, "Ime", first,
                "Prezime", last, "Lozinka (min. 8)", pass};

        if (!confirm(fields, "Registracija")) {
            return;
        }

        if (user.getText().trim().isEmpty() ||
                email.getText().trim().isEmpty() ||
                first.getText().trim().isEmpty() ||
                last.getText().trim().isEmpty() ||
                pass.getPassword().length == 0) {

            JOptionPane.showMessageDialog(this,
                    "Morate popuniti sva polja.",
                    "Greška",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.getText().contains("@")) {
            JOptionPane.showMessageDialog(this,
                    "Unesite ispravnu email adresu.",
                    "Greška",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (pass.getPassword().length < 8) {
            JOptionPane.showMessageDialog(this,
                    "Lozinka mora imati najmanje 8 karaktera.",
                    "Greška",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        api.call("/auth/register", Map.of("username", user.getText().trim(),
                        "email", email.getText().trim(),
                        "firstName", first.getText().trim(),
                        "lastName", last.getText().trim(),
                        "password", new String(pass.getPassword())),
                json -> info("Proveri email i aktiviraj nalog."));
    }

    private void forgot() {
        String email = JOptionPane.showInputDialog(this, "Email:");
        if (email != null) {
            api.call("/auth/forgot-password", Map.of("email", email), this::info);
        }
    }

    private void reset() {
        JTextField code = new JTextField();
        JPasswordField pass = new JPasswordField();
        if (confirm(new Object[]{"Kod iz emaila", code, "Nova lozinka", pass}, "Nova lozinka")) {
            api.call("/auth/reset-password",
                    Map.of("token", code.getText().trim(), "newPassword", new String(pass.getPassword())),
                    this::info);
        }
    }

    private boolean confirm(Object[] fields, String title) {
        return JOptionPane.showConfirmDialog(this, fields, title,
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION;
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}