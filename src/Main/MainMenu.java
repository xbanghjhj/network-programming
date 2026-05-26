package Main;

import javax.swing.*;
import java.awt.*;

// ===== TCP =====
import TCP.ChatTCP.TcpChatApp;
import TCP.FileTransfer.FileTransferApp;
import TCP.Geometry.GeometryApp;
import TCP.Equation.EquationApp;
import TCP.Calculator.CalculatorApp;
import TCP.GuessNumber.GuessNumberApp;

// ===== UDP =====
import UDP.ChatUDP.ChatUDPApp;
import UDP.Time.TimeApp;
import UDP.StringStat.StringStatApp;
import UDP.NumberCheck.NumberCheckApp;
import UDP.FileTransfer.FileTransferUDPApp;

public class MainMenu extends JFrame {

    // --- CÁC NÚT NHÓM TCP ---
    private final JButton btnTcpChat, btnTcpFile, btnTcpArea, btnTcpEquation, btnTcpCalc, btnTcpGuess;

    // --- CÁC NÚT NHÓM UDP ---
    private final JButton btnUdpChat, btnUdpTime, btnUdpString, btnUdpNumber, btnUdpFile;

    public MainMenu() {
        // Cấu hình cửa sổ chính
        setTitle("ĐỒ ÁN LẬP TRÌNH MẠNG - NGUYỄN XUÂN BẰNG");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        // Định dạng Font chuẩn theo bài Lab (Times New Roman)
        Font titleFont = new Font("Times New Roman", Font.BOLD, 18);
        Font btnFont   = new Font("Times New Roman", Font.PLAIN, 15);
        Font footerFont = new Font("Times New Roman", Font.BOLD | Font.ITALIC, 20);

        // 1. Tiêu đề trên cùng
        JLabel lblHeader = new JLabel("HỆ THỐNG ỨNG DỤNG CLIENT/SERVER (TCP & UDP)", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Times New Roman", Font.BOLD, 22));
        lblHeader.setForeground(new Color(0, 51, 153));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        add(lblHeader, BorderLayout.NORTH);

        // 2. Panel trung tâm chứa 2 cột chức năng
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // ==================== CỘT BÊN TRÁI: GIAO THỨC TCP ====================
        JPanel tcpPanel = new JPanel(new GridLayout(7, 1, 10, 15));
        tcpPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.BLUE, 2), "GIAO THỨC TCP", 0, 0, titleFont));
        tcpPanel.setBackground(new Color(240, 248, 255));

        btnTcpChat     = new JButton("Chương trình chat TCP");
        btnTcpFile     = new JButton("Truyền File Giữa 2 Máy Tính");
        btnTcpArea     = new JButton("Tính Diện Tích Hình Học");
        btnTcpEquation = new JButton("Giải Phương Trình");
        btnTcpCalc     = new JButton("Tính Toán Số Học");
        btnTcpGuess    = new JButton("Đoán Số Bí Mật (3 Level)");

        JButton[] tcpGroup = {btnTcpChat, btnTcpFile, btnTcpArea, btnTcpEquation, btnTcpCalc, btnTcpGuess};
        for (JButton btn : tcpGroup) {
            btn.setFont(btnFont);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            tcpPanel.add(btn);
        }

        // ==================== CỘT BÊN PHẢI: GIAO THỨC UDP ====================
        JPanel udpPanel = new JPanel(new GridLayout(6, 1, 10, 15));
        udpPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.RED, 2), "GIAO THỨC UDP", 0, 0, titleFont));
        udpPanel.setBackground(new Color(255, 245, 245));

        btnUdpChat   = new JButton("Chương Trình Chat UDP");
        btnUdpTime   = new JButton("Đồng Bộ Thời Gian Nhiều Client");
        btnUdpString = new JButton("Thống Kê Chuỗi Ký Tự");
        btnUdpNumber = new JButton("Kiểm Tra Số (Nguyên tố, Chẵn/Lẻ...)");
        btnUdpFile   = new JButton("Truyền File Giữa 2 Máy Tính");

        JButton[] udpGroup = {btnUdpChat, btnUdpTime, btnUdpString, btnUdpNumber, btnUdpFile};
        for (JButton btn : udpGroup) {
            btn.setFont(btnFont);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            udpPanel.add(btn);
        }

        centerPanel.add(tcpPanel);
        centerPanel.add(udpPanel);
        add(centerPanel, BorderLayout.CENTER);

        // ==================== PHẦN DƯỚI CÙNG: THÔNG TIN SINH VIÊN ====================
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel lblStudent = new JLabel("Nguyễn Xuân Bằng - MSSV: 52300177");
        lblStudent.setFont(footerFont);
        lblStudent.setForeground(new Color(153, 0, 0));
        footerPanel.add(lblStudent);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(footerPanel, BorderLayout.SOUTH);

        // ==================== XỬ LÝ SỰ KIỆN (EVENTS) ====================

        // Nhóm TCP
        btnTcpChat.addActionListener(e     -> openTcpChat());
        btnTcpFile.addActionListener(e     -> openFileTransfer());
        btnTcpArea.addActionListener(e     -> openGeometry());
        btnTcpEquation.addActionListener(e -> openEquation());
        btnTcpCalc.addActionListener(e     -> openCalculator());
        btnTcpGuess.addActionListener(e    -> openGuessNumber());

        // Nhóm UDP
        btnUdpChat.addActionListener(e   -> openUdpChat());
        btnUdpTime.addActionListener(e   -> openTimeSync());
        btnUdpString.addActionListener(e -> openStringStat());
        btnUdpNumber.addActionListener(e -> openNumberCheck());
        btnUdpFile.addActionListener(e   -> openUdpFile());
    }

    // ==================== CÁC HÀM MỞ ỨNG DỤNG ====================

    private void openTcpChat()      { new TcpChatApp().setVisible(true); }
    private void openFileTransfer() { new FileTransferApp().setVisible(true); }
    private void openGeometry()     { new GeometryApp().setVisible(true); }
    private void openEquation()     { new EquationApp().setVisible(true); }
    private void openCalculator()   { new CalculatorApp().setVisible(true); }
    private void openGuessNumber()  { new GuessNumberApp().setVisible(true); }
    private void openUdpChat()      { new ChatUDPApp().setVisible(true); }
    private void openTimeSync()     { new TimeApp().setVisible(true); }
    private void openStringStat()   { new StringStatApp().setVisible(true); }
    private void openNumberCheck()  { new NumberCheckApp().setVisible(true); }
    private void openUdpFile()      { new FileTransferUDPApp().setVisible(true); }

    public static void main(String[] args) {
        // Thiết lập giao diện hệ thống cho đẹp
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException e) {
        }

        SwingUtilities.invokeLater(() -> {
            // Hiển thị màn hình đăng nhập trước khi vào ứng dụng
            LoginDialog loginDialog = new LoginDialog(null);
            loginDialog.setVisible(true);

            // Chỉ mở menu chính nếu đăng nhập thành công
            if (loginDialog.isLoginSuccess()) {
                new MainMenu().setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}