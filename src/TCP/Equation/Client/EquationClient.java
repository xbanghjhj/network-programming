
package TCP.Equation.Client;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

/**
 * Client giải phương trình qua TCP (port 5003)
 * @author xuan bang
 */
public class EquationClient extends JFrame {

    private final JTextArea txtArea;
    private JComboBox<String> cboDegree;
    private JTextField txtA, txtB, txtC, txtD;
    private JLabel lblC, lblD;
    
    // Cho hệ phương trình 2 ẩn
    private JPanel panelHepta2, panelHepta3;
    private JTextField[] hepta2Fields = new JTextField[6];
    private JTextField[] hepta3Fields = new JTextField[12];
    
    private PrintWriter out;
    private boolean connected = false;

    public EquationClient() {
        setTitle("Equation Client - TCP");
        setSize(580, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitle = new JLabel("CLIENT - GIẢI PHƯƠNG TRÌNH", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 100, 0));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        txtArea = new JTextArea();
        txtArea.setEditable(false);
        txtArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(txtArea), BorderLayout.CENTER);

        // Panel nhập liệu
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Nhập hệ số phương trình"));

        // Chọn loại phương trình
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        typePanel.add(new JLabel("Loại phương trình:"));
        cboDegree = new JComboBox<>(new String[]{
            "Bậc 1:  ax + b = 0", 
            "Bậc 2:  ax² + bx + c = 0",
            "Bậc 3:  ax³ + bx² + cx + d = 0",
            "Hệ 2 PT (2 ẩn)",
            "Hệ 3 PT (3 ẩn)"
        });
        cboDegree.setFont(new Font("Times New Roman", Font.PLAIN, 12));
        typePanel.add(cboDegree);
        inputPanel.add(typePanel, BorderLayout.NORTH);

        // Panel chứa các input khác nhau
        JPanel centerPanel = new JPanel(new CardLayout());

        // Panel bậc 1 & 2 & 3
        JPanel panelBac123 = createBac123Panel();
        centerPanel.add(panelBac123, "BAC123");
        centerPanel.add(createHepta2Panel(), "HEPTA2");
        centerPanel.add(createHepta3Panel(), "HEPTA3");

        inputPanel.add(centerPanel, BorderLayout.CENTER);

        // Nút giải phương trình
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnSolve = new JButton("Giải Phương Trình");
        btnSolve.setFont(new Font("Times New Roman", Font.BOLD, 13));
        btnSolve.setBackground(new Color(0, 100, 0));
        btnSolve.setForeground(Color.BLACK);

        JButton btnHelp = new JButton("Hướng Dẫn");
        btnHelp.setFont(new Font("Times New Roman", Font.PLAIN, 12));

        buttonPanel.add(btnSolve);
        buttonPanel.add(btnHelp);
        inputPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(inputPanel, BorderLayout.SOUTH);

        cboDegree.addActionListener(e -> updatePanel(centerPanel));
        btnSolve.addActionListener(e -> sendRequest());
        btnHelp.addActionListener(e -> { if (out != null) out.println("HELP"); });

        setVisible(true);
        new Thread(this::startClient).start();
    }

    private JPanel createBac123Panel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        Font f = new Font("Times New Roman", Font.PLAIN, 12);

        panel.add(new JLabel("  Hệ số a:"));
        txtA = new JTextField();
        panel.add(txtA);

        panel.add(new JLabel("  Hệ số b:"));
        txtB = new JTextField();
        panel.add(txtB);

        lblC = new JLabel("  Hệ số c:");
        txtC = new JTextField();
        panel.add(lblC);
        panel.add(txtC);

        lblD = new JLabel("  Hệ số d:");
        txtD = new JTextField();
        lblD.setVisible(false);
        txtD.setVisible(false);
        panel.add(lblD);
        panel.add(txtD);

        return panel;
    }

    private JPanel createHepta2Panel() {
        panelHepta2 = new JPanel(new GridLayout(4, 1, 5, 5));
        
        panelHepta2.add(new JLabel("PT1: a₁x + b₁y = c₁", SwingConstants.CENTER));
        JPanel row1 = new JPanel(new GridLayout(1, 6, 3, 3));
        row1.add(new JLabel("  a₁:"));
        hepta2Fields[0] = new JTextField();
        row1.add(hepta2Fields[0]);
        row1.add(new JLabel("  b₁:"));
        hepta2Fields[1] = new JTextField();
        row1.add(hepta2Fields[1]);
        row1.add(new JLabel("  c₁:"));
        hepta2Fields[2] = new JTextField();
        row1.add(hepta2Fields[2]);
        panelHepta2.add(row1);

        panelHepta2.add(new JLabel("PT2: a₂x + b₂y = c₂", SwingConstants.CENTER));
        JPanel row2 = new JPanel(new GridLayout(1, 6, 3, 3));
        row2.add(new JLabel("  a₂:"));
        hepta2Fields[3] = new JTextField();
        row2.add(hepta2Fields[3]);
        row2.add(new JLabel("  b₂:"));
        hepta2Fields[4] = new JTextField();
        row2.add(hepta2Fields[4]);
        row2.add(new JLabel("  c₂:"));
        hepta2Fields[5] = new JTextField();
        row2.add(hepta2Fields[5]);
        panelHepta2.add(row2);

        return panelHepta2;
    }

    private JPanel createHepta3Panel() {
        panelHepta3 = new JPanel(new GridLayout(6, 1, 5, 5));

        panelHepta3.add(new JLabel("PT1: a₁x + b₁y + c₁z = d₁", SwingConstants.CENTER));
        JPanel row1 = new JPanel(new GridLayout(1, 8, 3, 3));
        row1.add(new JLabel("  a₁:"));
        hepta3Fields[0] = new JTextField();
        row1.add(hepta3Fields[0]);
        row1.add(new JLabel("  b₁:"));
        hepta3Fields[1] = new JTextField();
        row1.add(hepta3Fields[1]);
        row1.add(new JLabel("  c₁:"));
        hepta3Fields[2] = new JTextField();
        row1.add(hepta3Fields[2]);
        row1.add(new JLabel("  d₁:"));
        hepta3Fields[3] = new JTextField();
        row1.add(hepta3Fields[3]);
        panelHepta3.add(row1);

        panelHepta3.add(new JLabel("PT2: a₂x + b₂y + c₂z = d₂", SwingConstants.CENTER));
        JPanel row2 = new JPanel(new GridLayout(1, 8, 3, 3));
        row2.add(new JLabel("  a₂:"));
        hepta3Fields[4] = new JTextField();
        row2.add(hepta3Fields[4]);
        row2.add(new JLabel("  b₂:"));
        hepta3Fields[5] = new JTextField();
        row2.add(hepta3Fields[5]);
        row2.add(new JLabel("  c₂:"));
        hepta3Fields[6] = new JTextField();
        row2.add(hepta3Fields[6]);
        row2.add(new JLabel("  d₂:"));
        hepta3Fields[7] = new JTextField();
        row2.add(hepta3Fields[7]);
        panelHepta3.add(row2);

        panelHepta3.add(new JLabel("PT3: a₃x + b₃y + c₃z = d₃", SwingConstants.CENTER));
        JPanel row3 = new JPanel(new GridLayout(1, 8, 3, 3));
        row3.add(new JLabel("  a₃:"));
        hepta3Fields[8] = new JTextField();
        row3.add(hepta3Fields[8]);
        row3.add(new JLabel("  b₃:"));
        hepta3Fields[9] = new JTextField();
        row3.add(hepta3Fields[9]);
        row3.add(new JLabel("  c₃:"));
        hepta3Fields[10] = new JTextField();
        row3.add(hepta3Fields[10]);
        row3.add(new JLabel("  d₃:"));
        hepta3Fields[11] = new JTextField();
        row3.add(hepta3Fields[11]);
        panelHepta3.add(row3);

        return panelHepta3;
    }

    private void updatePanel(JPanel centerPanel) {
        CardLayout cl = (CardLayout) centerPanel.getLayout();
        int idx = cboDegree.getSelectedIndex();

        lblD.setVisible(idx == 2); // Bậc 3
        txtD.setVisible(idx == 2);

        if (idx < 3) {
            cl.show(centerPanel, "BAC123");
        } else if (idx == 3) {
            cl.show(centerPanel, "HEPTA2");
        } else {
            cl.show(centerPanel, "HEPTA3");
        }
    }

    private void startClient() {
        try {
            Socket socket = new Socket("localhost", 5003);
            connected = true;
            appendText("Đã kết nối tới Server!\n");
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            String msg;
            while ((msg = in.readLine()) != null) {
                appendText(msg + "\n");
            }
        } catch (IOException e) {
            appendText("Lỗi kết nối: " + e.getMessage() + "\n(Hãy khởi động Server trước!)");
        }
    }

    private void sendRequest() {
        if (!connected) { JOptionPane.showMessageDialog(this, "Chưa kết nối Server!"); return; }
        try {
            String request;
            int idx = cboDegree.getSelectedIndex();

            if (idx == 0 || idx == 1 || idx == 2) {
                // Bậc 1, 2, 3
                String type = idx == 0 ? "BAC1" : (idx == 1 ? "BAC2" : "BAC3");
                String a = txtA.getText().trim();
                String b = txtB.getText().trim();
                String c = txtC.getText().trim();
                
                if (idx == 2) {
                    String d = txtD.getText().trim();
                    request = type + "|" + a + "|" + b + "|" + c + "|" + d;
                } else {
                    request = type + "|" + a + "|" + b + (idx == 1 ? "|" + c : "");
                }
            } else if (idx == 3) {
                // Hệ 2 PT
                StringBuilder sb = new StringBuilder("HEPTA2");
                for (int i = 0; i < 6; i++) {
                    sb.append("|").append(hepta2Fields[i].getText().trim());
                }
                request = sb.toString();
            } else {
                // Hệ 3 PT
                StringBuilder sb = new StringBuilder("HEPTA3");
                for (int i = 0; i < 12; i++) {
                    sb.append("|").append(hepta3Fields[i].getText().trim());
                }
                request = sb.toString();
            }

            appendText("\n=== Gửi: " + request + " ===\n");
            out.println(request);
        } catch (Exception e) {
            appendText("Lỗi: " + e.getMessage() + "\n");
        }
    }

    private void appendText(String msg) {
        SwingUtilities.invokeLater(() -> txtArea.append(msg));
    }
}
