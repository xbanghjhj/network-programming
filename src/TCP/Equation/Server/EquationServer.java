/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package TCP.Equation.Server;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

/**
 * Server giải phương trình bậc 1, bậc 2 qua TCP (port 5003)
 * @author xuan bang
 */
public class EquationServer extends JFrame {

    private final JTextArea txtLog;

    public EquationServer() {
        setTitle("Equation Server - TCP (Port 5003)");
        setSize(520, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitle = new JLabel("SERVER - GIẢI PHƯƠNG TRÌNH", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 51, 153));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(txtLog), BorderLayout.CENTER);

        JLabel footer = new JLabel("Hỗ trợ: BAC1|a|b  |  BAC2|a|b|c  |  BAC3|a|b|c|d  |  HEPTA2|...  |  HEPTA3|...");
        footer.setFont(new Font("Times New Roman", Font.ITALIC, 11));
        footer.setForeground(Color.GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
        new Thread(this::startServer).start();
    }

    private void startServer() {
        try {
            ServerSocket serverSocket = new ServerSocket();
            serverSocket.setReuseAddress(true);
            serverSocket.bind(new java.net.InetSocketAddress(5003));
            log("Server đang lắng nghe tại cổng 5003...");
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
            out.println("Chào mừng! Nhập phương trình cần giải. Gõ 'HELP' để xem cú pháp. Gõ 'exit' để thoát.");
            String request;
            while ((request = in.readLine()) != null) {
                if (request.equalsIgnoreCase("exit")) { out.println("Tạm biệt!"); break; }
                if (request.equalsIgnoreCase("HELP")) {
                    out.println("=== CÚ PHÁP ===");
                    out.println("1. Phương trình bậc 1:");
                    out.println("   BAC1|a|b     → Giải ax + b = 0  (VD: BAC1|2|6)");
                    out.println("");
                    out.println("2. Phương trình bậc 2:");
                    out.println("   BAC2|a|b|c   → Giải ax² + bx + c = 0  (VD: BAC2|1|-5|6)");
                    out.println("");
                    out.println("3. Phương trình bậc 3:");
                    out.println("   BAC3|a|b|c|d → Giải ax³ + bx² + cx + d = 0  (VD: BAC3|1|0|-1|0)");
                    out.println("");
                    out.println("4. Hệ 2 PT bậc 1 (2 ẩn x,y):");
                    out.println("   HEPTA2|a1|b1|c1|a2|b2|c2");
                    out.println("   Giải: a1*x + b1*y = c1");
                    out.println("         a2*x + b2*y = c2");
                    out.println("   VD: HEPTA2|2|3|8|4|-1|5");
                    out.println("");
                    out.println("5. Hệ 3 PT bậc 1 (3 ẩn x,y,z):");
                    out.println("   HEPTA3|a1|b1|c1|d1|a2|b2|c2|d2|a3|b3|c3|d3");
                    out.println("   Giải: a1*x + b1*y + c1*z = d1");
                    out.println("         a2*x + b2*y + c2*z = d2");
                    out.println("         a3*x + b3*y + c3*z = d3");
                    out.println("   VD: HEPTA3|1|2|3|14|2|1|1|8|3|1|2|13");
                    continue;
                }
                String result = EquationSolver.solve(request);
                log("[Client] " + request + "\n[Kết quả]\n" + result + "\n---");
                // Gửi từng dòng kết quả
                for (String line : result.split("\n")) {
                    out.println(line);
                }
                out.println("---");
            }
        } catch (IOException e) {
            log("Client ngắt kết nối.");
        }
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> txtLog.append(msg + "\n"));
    }
}
