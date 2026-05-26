package UDP.ChatUDP;

import javax.swing.*;
import UDP.ChatUDP.Server.ChatServer;
import UDP.ChatUDP.Client.ChatClient;
import java.awt.*;

/**
 * Cửa sổ Menu Bar cho Chat UDP (Port 6004)
 */
public class ChatUDPApp extends JFrame {

    public ChatUDPApp() {
        setTitle("CHƯƠNG TRÌNH CHAT UDP");
        setSize(520, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JMenuBar menuBar = new JMenuBar();

        JMenu menu = new JMenu("Chat UDP");
        menu.setFont(new Font("SansSerif", Font.BOLD, 14));

        JMenuItem itemServer = new JMenuItem("Create Server");
        JMenuItem itemClient = new JMenuItem("Create Client");
        styleItem(itemServer);
        styleItem(itemClient);

        itemServer.addActionListener(e -> new ChatServer().setVisible(true));
        itemClient.addActionListener(e -> new ChatClient().setVisible(true));

        menu.add(itemServer);
        menu.add(itemClient);
        menuBar.add(menu);
        setJMenuBar(menuBar);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(
            "<html><center><span style='font-size:14pt;color:#555'>Chọn chức năng từ Menu Bar phía trên</span><br><br>"
            + "<span style='font-size:11pt;color:#999'>Chat UDP → Create Server / Create Client</span><br><br>"
            + "<span style='font-size:10pt;color:#aaa'>Khởi động Server trước, sau đó Client kết nối vào port 6004</span></center></html>",
            SwingConstants.CENTER);
        content.add(lbl, BorderLayout.CENTER);
        JLabel footer = new JLabel("UDP Chat – Port 6004", SwingConstants.CENTER);
        footer.setFont(new Font("Times New Roman", Font.ITALIC, 12));
        footer.setForeground(Color.LIGHT_GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        content.add(footer, BorderLayout.SOUTH);
        setContentPane(content);
    }

    private void styleItem(JMenuItem item) {
        item.setFont(new Font("SansSerif", Font.PLAIN, 13));
    }
}
