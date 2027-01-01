package rs.raf.client;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

class HomePanel extends JPanel {

    private static final String[] RESERVATION_COLUMNS =
            {"ID", "Karting", "Kategorija", "Gume", "Pocetak", "Trajanje", "Cena", "Popust", "Status"};

    private final ApiClient api;

    HomePanel(ApiClient api, String me) {
        this.api = api;
        String role = api.field(me, "role");
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JButton logout = Theme.button("ODJAVA", Theme.GREY);
        logout.addActionListener(e -> {
            api.token = null;
            Main.showLogin();
        });
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.label("APEX " + role.replace("ROLE_", ""), 28), BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.title(13));
        tabs.addTab("PROFIL", profile(me, role));
        if (role.equals("ROLE_USER")) {
            userTabs(tabs);
        } else {
            staffTabs(tabs, role.equals("ROLE_ADMIN"));
        }
        add(tabs, BorderLayout.CENTER);
    }

    private void userTabs(JTabbedPane tabs) {
        tabs.addTab("NOVA REZERVACIJA", newReservation());
        tabs.addTab("MOJE REZERVACIJE", table(null, RESERVATION_COLUMNS,
                action("POTVRDI"), action("IZMENI"), action("OTKAZI")));
        tabs.addTab("OBAVESTENJA", table(null, new String[]{"Tip", "Poruka", "Vreme"}));
    }

    private void staffTabs(JTabbedPane tabs, boolean admin) {
        JPanel filters = row(new JLabel("Status"),
                combo("SVI", "KREIRANA", "POTVRDJENA", "ZAVRSENA", "OTKAZANA", "ISTEKLA"),
                new JLabel("Datum"), new JTextField(10),
                new JLabel("Kategorija"), combo("SVE", "JUNIOR", "SENIOR", "TANDEM", "PRO"),
                action("PRETRAZI"));
        JButton cancel = Theme.button("OTKAZI", Theme.RED);
        cancel.addActionListener(e -> {
            if (JOptionPane.showInputDialog(this, "Napomena o otkazivanju:") != null) {
                notConnected();
            }
        });
        tabs.addTab("REZERVACIJE", table(filters, RESERVATION_COLUMNS, cancel, action("ZAVRSI VOZNJU")));

        String[] kartColumns = {"Oznaka", "Kategorija", "Snaga (KS)", "Status", "Aktivan"};
        if (!admin) {
            tabs.addTab("KARTINZI", table(null, kartColumns, action("SPREMAN"), action("U SERVISU")));
            return;
        }
        tabs.addTab("KARTINZI", table(null, kartColumns, action("SPREMAN"), action("U SERVISU"),
                action("DODAJ"), action("IZMENI"), action("DEAKTIVIRAJ")));
        tabs.addTab("GUME", table(null, new String[]{"Naziv", "Opis", "Aktivan"},
                action("DODAJ"), action("DEAKTIVIRAJ")));
        tabs.addTab("CENE", table(null, new String[]{"Kategorija", "Cena za 10 min", "Vazi od", "Aktivna"},
                action("NOVA CENA")));
        tabs.addTab("KORISNICI", users());
        tabs.addTab("SABLONI", table(null, new String[]{"Tip", "Naslov", "Tekst"},
                action("DODAJ"), action("IZMENI"), action("OBRISI")));
        JPanel archive = row(new JLabel("Tip"), new JTextField(10), new JLabel("Primalac"),
                new JTextField(12), new JLabel("Od"), new JTextField(8), new JLabel("Do"),
                new JTextField(8), action("FILTRIRAJ"));
        tabs.addTab("ARHIVA", table(archive, new String[]{"Tip", "Primalac", "Poruka", "Vreme"}));
    }

    private JPanel profile(String me, String role) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        panel.add(Theme.label(api.field(me, "firstName") + " " + api.field(me, "lastName"), 30));
        panel.add(new JLabel("Email: " + api.field(me, "email")));
        if (role.equals("ROLE_USER")) {
            panel.add(new JLabel("Zavrsene voznje: -"));
            panel.add(new JLabel("Trenutni popust: -"));
        }
        JButton edit = Theme.button("IZMENI PROFIL", Theme.RED);
        edit.addActionListener(e -> {
            JTextField first = new JTextField(api.field(me, "firstName"));
            JTextField last = new JTextField(api.field(me, "lastName"));
            JTextField email = new JTextField(api.field(me, "email"));
            Object[] fields = {"Ime", first, "Prezime", last, "Email", email};
            if (JOptionPane.showConfirmDialog(this, fields, "Izmena profila",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                api.put("/users/me", java.util.Map.of("firstName", first.getText(),
                        "lastName", last.getText(), "email", email.getText()), Main::showHome);
            }
        });
        panel.add(row(edit));
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 24));
        wrapper.add(panel);
        return wrapper;
    }

    private JPanel newReservation() {
        JPanel form = new JPanel(new GridLayout(0, 2, 12, 12));
        form.add(new JLabel("Kategorija"));
        form.add(combo("JUNIOR", "SENIOR", "TANDEM", "PRO"));
        form.add(new JLabel("Gume"));
        form.add(combo("SLICK", "RAIN"));
        form.add(new JLabel("Datum (dd.MM.gggg)"));
        form.add(new JTextField(12));
        form.add(new JLabel("Trajanje (min)"));
        form.add(combo("10", "20", "30", "40", "50", "60"));
        form.add(new JLabel("Napomena"));
        form.add(new JTextField(20));
        form.add(action("PRIKAZI SLOBODNE TERMINE"));
        form.add(action("REZERVISI"));
        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        wrapper.add(row(form), BorderLayout.NORTH);
        wrapper.add(table(null, new String[]{"Karting", "Pocetak", "Cena"}), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel users() {
        DefaultTableModel model = model(new String[]{"ID", "Korisnicko ime", "Email", "Uloga", "Blokiran"});
        JTable table = new JTable(model);
        table.setRowHeight(28);

        Runnable load = () -> api.call("/users", null, json -> {
            model.setRowCount(0);
            api.rows(json, "id", "username", "email", "role", "blocked").forEach(model::addRow);
        });

        JButton refresh = Theme.button("UCITAJ", Theme.RED);
        refresh.addActionListener(e -> load.run());
        JButton block = Theme.button("BLOKIRAJ", Theme.GREY);
        block.addActionListener(e -> change(table, "/block", load));
        JButton unblock = Theme.button("ODBLOKIRAJ", Theme.GREY);
        unblock.addActionListener(e -> change(table, "/unblock", load));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(row(refresh, block, unblock), BorderLayout.SOUTH);
        return panel;
    }

    private void change(JTable table, String action, Runnable reload) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Izaberite korisnika.");
            return;
        }
        api.put("/users/" + table.getValueAt(row, 0) + action, null, json -> reload.run());
    }

    private JPanel table(JPanel top, String[] columns, JButton... buttons) {
        return wrap(top, model(columns), buttons);
    }

    private DefaultTableModel model(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel wrap(JPanel top, DefaultTableModel model, JButton... buttons) {
        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(28);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        if (top != null) {
            panel.add(top, BorderLayout.NORTH);
        }
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(row(buttons), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel row(JComponent... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        for (JComponent component : components) {
            row.add(component);
        }
        return row;
    }

    private JComboBox<String> combo(String... options) {
        return new JComboBox<>(options);
    }

    private JButton action(String text) {
        JButton button = Theme.button(text, Theme.GREY);
        button.addActionListener(e -> notConnected());
        return button;
    }

    private void notConnected() {
        JOptionPane.showMessageDialog(this, "Ova opcija jos nije povezana sa servisom.");
    }
}