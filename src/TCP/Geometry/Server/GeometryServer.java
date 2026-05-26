/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package TCP.Geometry.Server;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

/**
 * Server tính diện tích hình học qua TCP (port 5002)
 * @author xuan bang
 */
public class GeometryServer extends JFrame {

    private final JTextArea txtLog;

    public GeometryServer() {
        setTitle("Geometry Server - TCP (Port 5002)");
        setSize(520, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitle = new JLabel("SERVER - TÍNH DIỆN TÍCH HÌNH HỌC", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 51, 153));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(txtLog), BorderLayout.CENTER);

        JLabel footer = new JLabel("  Hỗ trợ: TRON | VUONG | CHUNHAT | TAMGIAC | TGVUONG");
        footer.setFont(new Font("Times New Roman", Font.ITALIC, 12));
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
            serverSocket.bind(new java.net.InetSocketAddress(5002));
            log("Server đang lắng nghe tại cổng 5002...");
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
            out.println("Chào mừng! Nhập yêu cầu tính hình học (VD: TRON|5). Gõ 'HELP' để xem hướng dẫn. Gõ 'exit' để thoát.");
            String request;
            while ((request = in.readLine()) != null) {
                if (request.equalsIgnoreCase("exit")) { out.println("Tạm biệt!"); break; }
                if (request.equalsIgnoreCase("HELP")) {
                    out.println("=== HƯỚNG DẪN ===");
                    out.println("TRON|r          : Hình tròn bán kính r");
                    out.println("VUONG|a         : Hình vuông cạnh a");
                    out.println("CHUNHAT|a|b     : Hình chữ nhật dài a rộng b");
                    out.println("TAMGIAC|a|b|c   : Tam giác 3 cạnh a,b,c");
                    out.println("TGVUONG|a|b     : Tam giác vuông canh goc vuong a,b");
                    continue;
                }
                String result = ShapeCalculator.process(request);
                log("Client: " + request + "\n → " + result);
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
