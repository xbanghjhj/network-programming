
package TCP.Calculator.Server;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

/**
 * Server tính toán số học qua TCP (port 5004)
 * @author xuan bang
 */
public class CalculatorServer extends JFrame {

    private final JTextArea txtLog;

    public CalculatorServer() {
        setTitle("Calculator Server - TCP (Port 5004)");
        setSize(420, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // Header
        JLabel lblTitle = new JLabel("SERVER - TÍNH TOÁN SỐ HỌC", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 51, 153));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtLog.setBackground(new Color(248, 248, 248));
        add(new JScrollPane(txtLog), BorderLayout.CENTER);

        JLabel lblInfo = new JLabel("  Cú pháp: <số> <toán tử> <số>  |  VD: 10 + 5", SwingConstants.LEFT);
        lblInfo.setFont(new Font("Times New Roman", Font.ITALIC, 12));
        lblInfo.setForeground(Color.GRAY);
        lblInfo.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
        add(lblInfo, BorderLayout.SOUTH);

        setVisible(true);
        new Thread(this::startServer).start();
    }

    private void startServer() {
        try {
            ServerSocket serverSocket = new ServerSocket();
            serverSocket.setReuseAddress(true);
            serverSocket.bind(new java.net.InetSocketAddress(5004));
            log("Server đang lắng nghe tại cổng 5004...");
            log("Chờ kết nối từ Client...\n");

            while (true) {
                Socket socket = serverSocket.accept();
                log("Client kết nối: " + socket.getInetAddress().getHostAddress());
                new Thread(() -> handleClient(socket)).start();
            }
        } catch (IOException e) {
            log("Lỗi Server: " + e.getMessage());
        }
    }

    private void handleClient(Socket socket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)
        ) {
            out.println("Chào mừng! Nhập biểu thức tính (VD: 10 + 5). Gõ 'exit' để thoát.");
            String expr;
            while ((expr = in.readLine()) != null) {
                if (expr.equalsIgnoreCase("exit")) {
                    out.println("Tạm biệt!");
                    break;
                }
                String result = CalculatorLogic.calculate(expr);
                log("Yêu cầu: " + expr + "  →  " + result);
                out.println(result);
            }
        } catch (IOException e) {
            log("Client ngắt kết nối.");
        }
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> txtLog.append(msg + "\n"));
    }
}
