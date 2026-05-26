package UDP.FileTransfer;

import javax.swing.*;
import UDP.FileTransfer.Server.FileServer;
import UDP.FileTransfer.Client.FileClient;
import java.awt.*;

/**
 * Cửa sổ Menu Bar cho Truyền File qua UDP (Port 6005)
 */
public class FileTransferUDPApp extends JFrame {

    public FileTransferUDPApp() {
        setTitle("TRUYỀN FILE - UDP");
        setSize(520, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JMenuBar menuBar = new JMenuBar();

        JMenu menu = new JMenu("Truyền File UDP");
        menu.setFont(new Font("SansSerif", Font.BOLD, 14));

        JMenuItem itemServer = new JMenuItem("Create Server");
        JMenuItem itemClient = new JMenuItem("Create Client");
        itemServer.setFont(new Font("SansSerif", Font.PLAIN, 13));
        itemClient.setFont(new Font("SansSerif", Font.PLAIN, 13));

        itemServer.addActionListener(e -> new FileServer().setVisible(true));
        itemClient.addActionListener(e -> new FileClient().setVisible(true));

        menu.add(itemServer);
        menu.add(itemClient);
        menuBar.add(menu);
        setJMenuBar(menuBar);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(
            "<html><center><span style='font-size:14pt;color:#555'>Chọn chức năng từ Menu Bar phía trên</span><br><br>"
            + "<span style='font-size:11pt;color:#999'>Truyền File UDP → Create Server / Create Client</span></center></html>",
            SwingConstants.CENTER);
        content.add(lbl, BorderLayout.CENTER);
        JLabel footer = new JLabel("UDP File Transfer – Port 6005", SwingConstants.CENTER);
        footer.setFont(new Font("Times New Roman", Font.ITALIC, 12));
        footer.setForeground(Color.LIGHT_GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        content.add(footer, BorderLayout.SOUTH);
        setContentPane(content);
    }
}
