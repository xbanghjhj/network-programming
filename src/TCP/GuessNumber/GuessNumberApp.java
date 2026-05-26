package TCP.GuessNumber;

import javax.swing.*;
import java.awt.*;
import TCP.GuessNumber.Server.GuessServer;
import TCP.GuessNumber.Client.GuessClient;

/**
 * Launcher Menu cho Đoán Số qua TCP (Port 5000)
 */
public class GuessNumberApp extends JFrame {

    private static final Color C_MINT  = new Color(0xCC, 0xFF, 0xFF);
    private static final Color C_CORAL = new Color(240, 128, 128);
    private static final Color C_PEACH = new Color(255, 218, 185);
    private static final Color C_DARK  = new Color(60, 60, 80);

    public GuessNumberApp() {
        setTitle("ĐOÁN SỐ - TCP");
        setSize(520, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // ─── MENU BAR ──────────────────────────────────────────
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(C_CORAL);

        JMenu menu = new JMenu("Đoán Số TCP");
        menu.setFont(new Font("Times New Roman", Font.BOLD, 15));
        menu.setForeground(Color.BLACK);

        JMenuItem itemServer = new JMenuItem("🖥️  Create Server (Port 5000)");
        JMenuItem itemClient = new JMenuItem("💻  Create Client");
        itemServer.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        itemClient.setFont(new Font("Times New Roman", Font.PLAIN, 14));

        itemServer.addActionListener(e -> new GuessServer().setVisible(true));
        itemClient.addActionListener(e -> new GuessClient().setVisible(true));

        menu.add(itemServer);
        menu.add(itemClient);
        menuBar.add(menu);
        setJMenuBar(menuBar);

        // ─── CONTENT ───────────────────────────────────────────
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(C_MINT);
        content.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Icon / tiêu đề
        JLabel lblIcon = new JLabel("🎯", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        content.add(lblIcon, BorderLayout.NORTH);

        // Description
        JLabel lblDesc = new JLabel(
            "<html><center>" +
            "<span style='font-size:14pt;color:#333'>Chương Trình <b>Đoán Số</b> qua giao thức TCP</span><br><br>" +
            "<span style='font-size:11pt;color:#555'>" +
            "🟢 <b>Level Dễ</b>: Đoán số từ 1 – 20<br>" +
            "🟡 <b>Level Trung Bình</b>: Đoán số từ 21 – 100<br>" +
            "🔴 <b>Level Khó</b>: Đoán số từ 101 – 999 + <i>Gợi ý thông minh</i>" +
            "</span><br><br>" +
            "<span style='font-size:10pt;color:#888'>Chọn chức năng từ Menu Bar ở trên</span>" +
            "</center></html>",
            SwingConstants.CENTER);
        content.add(lblDesc, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("TCP Đoán Số – Port 5000", SwingConstants.CENTER);
        footer.setFont(new Font("Times New Roman", Font.ITALIC, 12));
        footer.setForeground(Color.LIGHT_GRAY);
        content.add(footer, BorderLayout.SOUTH);

        setContentPane(content);
    }
}
