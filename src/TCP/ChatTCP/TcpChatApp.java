package TCP.ChatTCP;

import javax.swing.*;
import java.awt.*;
import TCP.ChatTCP.Server.ChatServer;
import TCP.ChatTCP.Client.ChatClient;

/**
 *   Menu: [Chat Program]  [File Transfer]  [Other Applications]
 *         -> Create Server
 *         -> Create Client
 */
public class TcpChatApp extends JFrame {

    public TcpChatApp() {
        setTitle("CHƯƠNG TRÌNH CHAT TCP");
        setSize(520, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // ===== MENU BAR =====
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(230, 230, 230));
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        // --- Menu 1: Chat Program ---
        JMenu menuChat = new JMenu("Chat Program");
        menuChat.setFont(new Font("SansSerif", Font.BOLD, 14));
        menuChat.setForeground(Color.BLACK);

        JMenuItem itemCreateServer = new JMenuItem("Create Server");
        JMenuItem itemCreateClient = new JMenuItem("Create Client");

        styleMenuItem(itemCreateServer);
        styleMenuItem(itemCreateClient);

        itemCreateServer.addActionListener(e -> {
            new ChatServer().setVisible(true);
        });

        itemCreateClient.addActionListener(e -> {
            new ChatClient().setVisible(true);
        });

        menuChat.add(itemCreateServer);
        menuChat.add(itemCreateClient);

        menuBar.add(menuChat);

        setJMenuBar(menuBar);

        // ===== PANEL NỘI DUNG TRUNG TÂM =====
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(
            "<html><center><span style='font-size:14pt;color:#555'>Chọn chức năng từ Menu Bar phía trên</span><br><br>"
            + "<span style='font-size:11pt;color:#999'>Chat Program → Create Server / Create Client</span><br><br>"
            + "<span style='font-size:10pt;color:#aaa'>Khởi động Server trước, sau đó Client kết nối vào port 2026</span></center></html>",
            SwingConstants.CENTER);
        content.add(lbl, BorderLayout.CENTER);
        JLabel footer = new JLabel("TCP Chat – Port 2026", SwingConstants.CENTER);
        footer.setFont(new Font("Times New Roman", Font.ITALIC, 12));
        footer.setForeground(Color.LIGHT_GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        content.add(footer, BorderLayout.SOUTH);
        setContentPane(content);
    }

    private void styleMenuItem(JMenuItem item) {
        item.setFont(new Font("SansSerif", Font.PLAIN, 13));
        item.setBackground(Color.WHITE);
        item.setForeground(Color.BLACK);
    }
}
