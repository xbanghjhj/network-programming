
package TCP.Calculator.Client;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

/**
 * Client tính toán số học qua TCP (port 5004)
 * @author xuan bang
 */
public class CalculatorClient extends JFrame {

    private final JTextArea txtArea;
    private final JTextField txtInput;
    private PrintWriter out;
    private boolean connected = false;

    public CalculatorClient() {
        setTitle("Calculator Client - TCP");
        setSize(480, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // Header
        JLabel lblTitle = new JLabel("CLIENT - TÍNH TOÁN SỐ HỌC", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 100, 0));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        // Text area hiển thị kết quả
        txtArea = new JTextArea();
        txtArea.setEditable(false);
        txtArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(txtArea), BorderLayout.CENTER);

        // Panel nhập liệu
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        JLabel lblHint = new JLabel("Nhập biểu thức:");
        lblHint.setFont(new Font("Times New Roman", Font.PLAIN, 13));
        inputPanel.add(lblHint, BorderLayout.NORTH);

        JPanel rowPanel = new JPanel(new BorderLayout(5, 0));
        txtInput = new JTextField();
        txtInput.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        JButton btnSend = new JButton("Tính");
        btnSend.setFont(new Font("Times New Roman", Font.BOLD, 13));
        btnSend.setBackground(new Color(0, 100, 0));
        btnSend.setForeground(Color.BLACK);

        rowPanel.add(txtInput, BorderLayout.CENTER);
        rowPanel.add(btnSend, BorderLayout.EAST);
        inputPanel.add(rowPanel, BorderLayout.CENTER);

        add(inputPanel, BorderLayout.SOUTH);

        btnSend.addActionListener(e -> sendExpression());
        txtInput.addActionListener(e -> sendExpression());

        setVisible(true);
        new Thread(this::startClient).start();
    }

    private void startClient() {
        try {
            Socket socket = new Socket("localhost", 5004);
            appendText("Đã kết nối tới Server!\n");
            connected = true;

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            String msg;
            while ((msg = in.readLine()) != null) {
                appendText("Server: " + msg + "\n");
            }
        } catch (IOException e) {
            appendText("Lỗi kết nối: " + e.getMessage() + "\n(Hãy khởi động Server trước!)");
        }
    }

    private void sendExpression() {
        if (!connected) {
            JOptionPane.showMessageDialog(this, "Chưa kết nối tới Server!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String expr = txtInput.getText().trim();
        if (expr.isEmpty()) return;
        appendText("Bạn: " + expr + "\n");
        out.println(expr);
        txtInput.setText("");
    }

    private void appendText(String msg) {
        SwingUtilities.invokeLater(() -> txtArea.append(msg));
    }
}
