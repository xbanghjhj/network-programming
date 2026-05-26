/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UDP.NumberCheck.Server;

import javax.swing.*;
import java.awt.*;
import java.net.*;

/**
 * Server kiểm tra số qua UDP (port 6003)
 * @author xuan bang
 */
public class NumberServer extends JFrame {

    private final JTextArea txtLog;

    public NumberServer() {
        setTitle("NumberCheck Server - UDP (Port 6003)");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitle = new JLabel("SERVER - KIỂM TRA SỐ (UDP)", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 51, 153));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(txtLog), BorderLayout.CENTER);

        JLabel footer = new JLabel("  Kiểm tra: Chẵn/Lẻ | Nguyên tố | Hoàn hảo | Fibonacci | Armstrong | Palindrome");
        footer.setFont(new Font("Times New Roman", Font.ITALIC, 11));
        footer.setForeground(Color.GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
        new Thread(this::startServer).start();
    }

    private void startServer() {
        try (DatagramSocket socket = new DatagramSocket(6003)) {
            log("Server UDP đang lắng nghe cổng 6003...\n");
            byte[] buf = new byte[1024];

            while (true) {
                DatagramPacket request = new DatagramPacket(buf, buf.length);
                socket.receive(request);

                String input = new String(request.getData(), 0, request.getLength(), "UTF-8").trim();
                log("[Client " + request.getAddress().getHostAddress() + "] Số: " + input);

                String result = NumberUtils.checkNumber(input);
                log(result + "\n");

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
