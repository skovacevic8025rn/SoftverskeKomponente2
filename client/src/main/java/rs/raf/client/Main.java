package rs.raf.client;

import javax.swing.*;
import java.awt.*;

public class Main {

    private static JFrame frame;
    private static final ApiClient api = new ApiClient();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.setup();
            frame = new JFrame("APEX");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 760);
            frame.setLocationRelativeTo(null);
            showLogin();
            frame.setVisible(true);
        });
    }

    static void showLogin() {
        show(new LoginPanel(api));
    }

    static void showHome(String json) {
        show(new HomePanel(api, json));
    }

    private static void show(JPanel content) {
        JPanel root = new JPanel(new BorderLayout());
        root.add(Theme.navbar(), BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        frame.setContentPane(root);
        frame.revalidate();
    }
}