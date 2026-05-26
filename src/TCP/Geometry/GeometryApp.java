package TCP.Geometry;

import javax.swing.*;
import TCP.Geometry.Server.GeometryServer;
import TCP.Geometry.Client.GeometryClient;
import java.awt.*;

/**
 * Cửa sổ Menu Bar cho Tính Diện Tích Hình Học qua TCP (Port 5002)
 */
public class GeometryApp extends JFrame {

    public GeometryApp() {
        setTitle("TÍNH DIỆN TÍCH HÌNH HỌC - TCP");
        setSize(520, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JMenuBar menuBar = new JMenuBar();

        JMenu menu = new JMenu("Tính Diện Tích");
        menu.setFont(new Font("SansSerif", Font.BOLD, 14));

        JMenuItem itemServer = new JMenuItem("Create Server");
        JMenuItem itemClient = new JMenuItem("Create Client");
        styleItem(itemServer);
        styleItem(itemClient);

        itemServer.addActionListener(e -> new GeometryServer().setVisible(true));
        itemClient.addActionListener(e -> new GeometryClient().setVisible(true));

        menu.add(itemServer);
        menu.add(itemClient);
        menuBar.add(menu);
        setJMenuBar(menuBar);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(
            "<html><center><span style='font-size:14pt;color:#555'>Chọn chức năng từ Menu Bar phía trên</span><br><br>"
            + "<span style='font-size:11pt;color:#999'>Tính Diện Tích → Create Server / Create Client</span></center></html>",
            SwingConstants.CENTER);
        content.add(lbl, BorderLayout.CENTER);
        JLabel footer = new JLabel("TCP Geometry – Port 5002", SwingConstants.CENTER);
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
