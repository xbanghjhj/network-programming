/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UDP.NumberCheck.Client;

import javax.swing.*;
import java.awt.*;
import java.net.*;

/**
 * Client kiểm tra số qua UDP (port 6003)
 * @author xuan bang
 */
public class NumberClient extends JFrame {

    private final JTextField txtNumber;
    private final JTextArea txtResult;

    public NumberClient() {
        setTitle("NumberCheck Client - UDP");
        setSize(480, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitle = new JLabel("CLIENT - KIỂM TRA SỐ (UDP)", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 100, 0));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        // Nhập số
        JPanel inputPanel = new JPanel(new BorderLayout(8, 8));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Nhập số cần kiểm tra"));

        txtNumber = new JTextField();
        txtNumber.setFont(new Font("Times New Roman", Font.PLAIN, 18));
        txtNumber.setHorizontalAlignment(JTextField.CENTER);

        JButton btnCheck = new JButton("Kiểm Tra Số");
        btnCheck.setFont(new Font("Times New Roman", Font.BOLD, 14));
        btnCheck.setBackground(new Color(0, 100, 0));
        btnCheck.setForeground(Color.BLACK);
        btnCheck.setCursor(new Cursor(Cursor.HAND_CURSOR));

        inputPanel.add(txtNumber, BorderLayout.CENTER);
        inputPanel.add(btnCheck, BorderLayout.SOUTH);
        add(inputPanel, BorderLayout.NORTH);

        // Kết quả
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Kết quả từ Server"));
        txtResult = new JTextArea();
        txtResult.setEditable(false);
        txtResult.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultPanel.add(new JScrollPane(txtResult), BorderLayout.CENTER);
        add(resultPanel, BorderLayout.CENTER);

        btnCheck.addActionListener(e -> sendRequest());
        txtNumber.addActionListener(e -> sendRequest());

        setVisible(true);
    }

    private void sendRequest() {
        String input = txtNumber.getText().trim();
        if (input.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập một số nguyên!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.setSoTimeout(5000);

                byte[] sendData = input.getBytes("UTF-8");
                InetAddress serverAddr = InetAddress.getByName("localhost");
                socket.send(new DatagramPacket(sendData, sendData.length, serverAddr, 6003));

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
