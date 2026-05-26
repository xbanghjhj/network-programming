
package TCP.Geometry.Client;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

/**
 * Client tính diện tích hình học qua TCP (port 5002)
 * @author xuan bang
 */
public class GeometryClient extends JFrame {

    private final JTextArea txtArea;
    private final JComboBox<String> cboShape;
    private final JTextField txtParam1;
    private final JTextField txtParam2;
    private final JTextField txtParam3;
    private final JLabel lblParam1;
    private final JLabel lblParam2;
    private final JLabel lblParam3;
    private PrintWriter out;
    private boolean connected = false;

    public GeometryClient() {
        setTitle("Geometry Client - TCP");
        setSize(500, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // Header
        JLabel lblTitle = new JLabel("CLIENT - TÍNH DIỆN TÍCH HÌNH HỌC", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 100, 0));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        // Kết quả
        txtArea = new JTextArea();
        txtArea.setEditable(false);
        txtArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(txtArea), BorderLayout.CENTER);

        // Panel nhập liệu
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 8, 8));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Thông số hình học"));
        inputPanel.setFont(new Font("Times New Roman", Font.PLAIN, 13));

        Font f = new Font("Times New Roman", Font.PLAIN, 13);

        inputPanel.add(new JLabel("  Chọn loại hình:", SwingConstants.LEFT));
        cboShape = new JComboBox<>(new String[]{"Hình Tròn", "Hình Vuông", "Hình Chữ Nhật", "Tam Giác", "Tam Giác Vuông"});
        cboShape.setFont(f);
        inputPanel.add(cboShape);

        lblParam1 = new JLabel("  Bán kính (r):", SwingConstants.LEFT);
        lblParam1.setFont(f);
        txtParam1 = new JTextField();
        inputPanel.add(lblParam1);
        inputPanel.add(txtParam1);

        lblParam2 = new JLabel("  Tham số 2:", SwingConstants.LEFT);
        lblParam2.setFont(f);
        txtParam2 = new JTextField();
        lblParam2.setVisible(false);
        txtParam2.setVisible(false);
        inputPanel.add(lblParam2);
        inputPanel.add(txtParam2);

        lblParam3 = new JLabel("  Tham số 3:", SwingConstants.LEFT);
        lblParam3.setFont(f);
        txtParam3 = new JTextField();
        lblParam3.setVisible(false);
        txtParam3.setVisible(false);
        inputPanel.add(lblParam3);
        inputPanel.add(txtParam3);

        JButton btnCalc = new JButton("Tính Toán");
        btnCalc.setFont(new Font("Times New Roman", Font.BOLD, 13));
        btnCalc.setBackground(new Color(0, 100, 0));
        btnCalc.setForeground(Color.BLACK);

        JButton btnHelp = new JButton("Hướng Dẫn");
        btnHelp.setFont(f);

        inputPanel.add(btnCalc);
        inputPanel.add(btnHelp);

        // Padding row
        inputPanel.add(new JLabel());
        inputPanel.add(new JLabel());

        add(inputPanel, BorderLayout.SOUTH);

        // Cập nhật nhãn khi đổi hình
        cboShape.addActionListener(e -> updateParams());
        btnCalc.addActionListener(e -> sendRequest());
        btnHelp.addActionListener(e -> sendHelp());

        updateParams();
        setVisible(true);
        new Thread(this::startClient).start();
    }

    private void updateParams() {
        int idx = cboShape.getSelectedIndex();
        lblParam2.setVisible(false); txtParam2.setVisible(false);
        lblParam3.setVisible(false); txtParam3.setVisible(false);
        switch (idx) {
            case 0 -> // Tròn
                lblParam1.setText("  Bán kính (r):");
            case 1 -> // Vuông
                lblParam1.setText("  Cạnh (a):");
            case 2 -> {
                // Chữ nhật
                lblParam1.setText("  Chiều dài (a):");
                lblParam2.setText("  Chiều rộng (b):");
                lblParam2.setVisible(true); txtParam2.setVisible(true);
            }
            case 3 -> {
                // Tam giác thường
                lblParam1.setText("  Cạnh a:");
                lblParam2.setText("  Cạnh b:");
                lblParam3.setText("  Cạnh c:");
                lblParam2.setVisible(true); txtParam2.setVisible(true);
                lblParam3.setVisible(true); txtParam3.setVisible(true);
            }
            case 4 -> {
                // Tam giác vuông
                lblParam1.setText("  Cạnh góc vuông a:");
                lblParam2.setText("  Cạnh góc vuông b:");
                lblParam2.setVisible(true); txtParam2.setVisible(true);
            }
        }
        revalidate(); repaint();
    }

    private void startClient() {
        try {
            Socket socket = new Socket("localhost", 5002);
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

    private void sendRequest() {
        if (!connected) { JOptionPane.showMessageDialog(this, "Chưa kết nối tới Server!"); return; }
        try {
            int idx = cboShape.getSelectedIndex();
            String request;
            switch (idx) {
                case 0 -> request = "TRON|" + txtParam1.getText().trim();
                case 1 -> request = "VUONG|" + txtParam1.getText().trim();
                case 2 -> request = "CHUNHAT|" + txtParam1.getText().trim() + "|" + txtParam2.getText().trim();
                case 3 -> request = "TAMGIAC|" + txtParam1.getText().trim() + "|" + txtParam2.getText().trim() + "|" + txtParam3.getText().trim();
                case 4 -> request = "TGVUONG|" + txtParam1.getText().trim() + "|" + txtParam2.getText().trim();
                default -> {
                    return;
                }
            }
            appendText("Gửi: " + request + "\n");
            out.println(request);
        } catch (Exception e) {
            appendText("Lỗi: " + e.getMessage() + "\n");
        }
    }

    private void sendHelp() {
        if (!connected) return;
        out.println("HELP");
    }

    private void appendText(String msg) {
        SwingUtilities.invokeLater(() -> txtArea.append(msg));
    }
}
