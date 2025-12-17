import java.awt.*;
import javax.swing.*;

public class ChatUI {

    // Theme colors
    static Color LIGHT = Color.WHITE;
    static Color YELLOW = new Color(255, 255, 0);
    static Color BLUE = new Color(220, 230, 250);

    public static void main(String[] args) {

        // ---------- LOGIN ----------
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();

        Object[] login = {
                "Username:", user,
                "Password:", pass
        };

        int ok = JOptionPane.showConfirmDialog(
                null,
                login,
                "Login",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (ok != JOptionPane.OK_OPTION) return;

        ChatClient client = new ChatClient(
                user.getText(),
                new String(pass.getPassword())
        );

        // ---------- MAIN FRAME ----------
        JFrame frame = new JFrame("Bonny Chat App");
        frame.setSize(650, 720);
        frame.setLayout(new BorderLayout());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ---------- CHAT AREA ----------
        JTextArea chat = new JTextArea();
        chat.setEditable(false);

        JScrollPane scroll = new JScrollPane(chat);

        // ---------- INPUT AREA ----------
        JTextField input = new JTextField();
        JButton send = new JButton("Send");
        JButton disconnect = new JButton("Disconnect");

        // ---------- THEME ----------
        JComboBox<String> theme =
                new JComboBox<>(new String[]{"Light", "Yellow", "Blue"});

        // ---------- TOP PANEL (LEFT) ----------
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(disconnect);
        top.add(theme);

        // ---------- BOTTOM PANEL ----------
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(input, BorderLayout.CENTER);
        bottom.add(send, BorderLayout.EAST);

        // ---------- ADD TO FRAME ----------
        frame.add(top, BorderLayout.NORTH);
        frame.add(scroll, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);

        // ---------- EVENTS ----------

        // Theme change
        theme.addActionListener(e -> {
            String t = theme.getSelectedItem().toString();
            if (t.equals("Yellow")) {
                chat.setBackground(YELLOW);
            } else if (t.equals("Blue")) {
                chat.setBackground(BLUE);
            } else {
                chat.setBackground(LIGHT);
            }
        });

        // Send message
        send.addActionListener(e -> {
            client.send(input.getText());
            input.setText("");
        });

        // Disconnect confirmation
        disconnect.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Are you sure you want to disconnect?",
                    "Confirm",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                client.disconnect();
                frame.dispose();
            }
        });

        // ---------- RECEIVE MESSAGES ----------
        new Thread(() -> {
            try {
                String msg;
                while ((msg = client.reader().readLine()) != null) {
                    chat.append(msg + "\n");
                }
            } catch (Exception ignored) {
            }
        }).start();

        frame.setVisible(true);
    }
}
