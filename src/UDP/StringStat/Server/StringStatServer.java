/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UDP.StringStat.Server;

import javax.swing.*;
import java.awt.*;
import java.net.*;

/**
 * Server thống kê chuỗi qua UDP (port 6002)
 * @author xuan bang
 */
public class StringStatServer extends JFrame {

    private final JTextArea txtLog;

    public StringStatServer() {
        setTitle("StringStat Server - UDP (Port 6002)");
        setSize(520, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitle = new JLabel("SERVER - THỐNG KÊ CHUỖI (UDP)", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 51, 153));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(txtLog), BorderLayout.CENTER);

        JLabel footer = new JLabel("  Nhận chuỗi từ Client và trả về thống kê chi tiết");
        footer.setFont(new Font("Times New Roman", Font.ITALIC, 12));
        footer.setForeground(Color.GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
        new Thread(this::startServer).start();
    }

    private void startServer() {
        try (DatagramSocket socket = new DatagramSocket(6002)) {
            log("Server UDP đang lắng nghe cổng 6002...\n");
            byte[] buf = new byte[65535];

            while (true) {
                DatagramPacket request = new DatagramPacket(buf, buf.length);
                socket.receive(request);

                String input = new String(request.getData(), 0, request.getLength(), "UTF-8");
                log("[Client " + request.getAddress().getHostAddress() + "] Chuỗi: \"" + input + "\"");

                String result = StringAnalyzer.analyze(input);
                log(result + "\n");

                // Gửi từng dòng kết quả về client
                byte[] responseData = result.getBytes("UTF-8");
                DatagramPacket response = new DatagramPacket(
                        responseData, responseData.length,
                        request.getAddress(), request.getPort());
                socket.send(response);
            }
        } catch (Exception e) {
            log("Lỗi Server: " + e.getMessage());
        }
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> txtLog.append(msg + "\n"));
    }
}
