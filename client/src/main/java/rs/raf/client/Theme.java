package rs.raf.client;

import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import java.awt.*;

final class Theme {

    static final Color BG = new Color(0x15151E);
    static final Color PANEL = new Color(0x1F1F2B);
    static final Color RED = new Color(0xE10600);
    static final Color GREY = new Color(0x38384A);

    static void setup() {
        FlatDarkLaf.setup();
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Panel.background", BG);
        UIManager.put("Button.arc", 14);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusColor", RED);
        UIManager.put("TabbedPane.underlineColor", RED);
        UIManager.put("TabbedPane.tabHeight", 44);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("TableHeader.background", PANEL);
        UIManager.put("TableHeader.foreground", Color.WHITE);
    }

    static Font title(int size) {
        return new Font("Segoe UI", Font.BOLD, size);
    }

    static Font heavy(int size) {
        return new Font("Segoe UI Black", Font.PLAIN, size);
    }

    static JLabel label(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(title(size));
        label.setForeground(Color.WHITE);
        return label;
    }

    static <T extends AbstractButton> T style(T button, Color color) {
        button.setFont(title(13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(10, 18, 10, 18));
        return button;
    }

    static JButton button(String text, Color color) {
        return style(new JButton(text), color);
    }

    static JComponent navbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 28, 12));
        bar.setBackground(RED);
        JLabel logo = label("APEX", 24);
        logo.setFont(heavy(24));
        bar.add(logo);
        for (String item : new String[]{"Trke", "Termini", "Kartinzi", "Rang lista"}) {
            bar.add(label(item, 15));
        }
        return bar;
    }
}