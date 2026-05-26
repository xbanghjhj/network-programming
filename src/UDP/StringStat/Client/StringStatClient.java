/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UDP.StringStat.Client;

import javax.swing.*;
import java.awt.*;
import java.net.*;

/**
 * Client thống kê chuỗi qua UDP (port 6002)
 * @author xuan bang
 */
public class StringStatClient extends JFrame {

    private final JTextArea txtInput;
    private final JTextArea txtResult;

    public StringStatClient() {
        setTitle("StringStat Client - UDP");
        setSize(500, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitle = new JLabel("CLIENT - THỐNG KÊ CHUỖI (UDP)", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 100, 0));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        // Panel nhập chuỗi
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createTitledBorder("Nhập chuỗi cần phân tích"));
        txtInput = new JTextArea(4, 1);
        txtInput.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        txtInput.setLineWrap(true);
        topPanel.add(new JScrollPane(txtInput), BorderLayout.CENTER);

        JButton btnAnalyze = new JButton("Phân Tích Chuỗi");
        btnAnalyze.setFont(new Font("Times New Roman", Font.BOLD, 14));
        btnAnalyze.setBackground(new Color(0, 100, 0));
        btnAnalyze.setForeground(Color.BLACK);
        btnAnalyze.setCursor(new Cursor(Cursor.HAND_CURSOR));
        topPanel.add(btnAnalyze, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Kết quả
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Kết quả từ Server"));
        txtResult = new JTextArea();
        txtResult.setEditable(false);
        txtResult.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultPanel.add(new JScrollPane(txtResult), BorderLayout.CENTER);
        add(resultPanel, BorderLayout.CENTER);

        btnAnalyze.addActionListener(e -> sendRequest());

        setVisible(true);
    }

    private void sendRequest() {
        String input = txtInput.getText().trim();
        if (input.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập chuỗi cần phân tích!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.setSoTimeout(5000);

                byte[] sendData = input.getBytes("UTF-8");
                InetAddress serverAddr = InetAddress.getByName("localhost");
                DatagramPacket sendPkt = new DatagramPacket(sendData, sendData.length, serverAddr, 6002);
                socket.send(sendPkt);

                byte[] recvBuf = new byte[65535];
                DatagramPacket recvPkt = new DatagramPacket(recvBuf, recvBuf.length);
                socket.receive(recvPkt);

                String result = new String(recvPkt.getData(), 0, recvPkt.getLength(), "UTF-8");
                SwingUtilities.invokeLater(() -> txtResult.setText(result));

            } catch (SocketTimeoutException e) {
                SwingUtilities.invokeLater(() ->
                        txtResult.setText("Lỗi: Hết thời gian chờ! Server chưa khởi động?"));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() ->
                        txtResult.setText("Lỗi: " + e.getMessage()));
            }
        }).start();
    }
}
