package TCP.GuessNumber.Client;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

/**
 * Client Đoán Số – TCP (Port 5000)
 */
public class GuessClient extends JFrame {

    private static final int PORT = 5000;

    // Palette
    private static final Color C_MINT  = new Color(0xCC, 0xFF, 0xFF);
    private static final Color C_CORAL = new Color(240, 128, 128);
    private static final Color C_CREAM = new Color(250, 250, 210);
    private static final Color C_PEACH = new Color(255, 218, 185);
    private static final Color C_DARK  = new Color(60, 60, 80);

    // UI
    private final JTextField   txtGuess;
    private final JButton      btnSend;
    private final JButton      btnConnect;
    private final JTextArea    txtHistory;
    private final JLabel       lblRange;
    private final JLabel       lblAttempts;
    private final JLabel       lblFeedback;
    private final JPanel       panelGame;
    private final JProgressBar progressBar;

    // Level selector
    private final JComboBox<String> cmbLevel;

    // Network
    private Socket       socket;
    private BufferedReader br;
    private PrintWriter    pw;

    private int  attempts  = 0;
    private int  minRange  = 1;
    private int  maxRange  = 20;
    private boolean gaming = false;
    private int  guessMin, guessMax; // binary-search tracker

    public GuessClient() {
        setTitle("Guess Number Client – TCP");
        setSize(520, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(C_MINT);

        // ─── HEADER ─────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(C_CORAL);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel lblTitle = new JLabel("CLIENT – ĐOÁN SỐ (TCP)", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ─── CENTER ──────────────────────────────────────────
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(C_MINT);
        center.setBorder(BorderFactory.createEmptyBorder(10, 18, 6, 18));

        // -- Kết nối & chọn level --
        JPanel connectPanel = new JPanel(new GridBagLayout());
        connectPanel.setBackground(C_PEACH);
        connectPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(C_CORAL, 2), "  Kết Nối & Chọn Level  ",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Times New Roman", Font.BOLD, 13), C_CORAL));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx=0; gbc.gridy=0; gbc.weightx=0;
        connectPanel.add(makeLabel("Chọn Level:"), gbc);

        String[] levelOpts = {"Dễ  (1 – 20)", "Trung Bình  (21 – 100)", "Khó  (101 – 999) + Gợi Ý"};
        cmbLevel = new JComboBox<>(levelOpts);
        cmbLevel.setFont(new Font("Times New Roman", Font.BOLD, 13));
        cmbLevel.setBackground(Color.BLACK);
        gbc.gridx=1; gbc.weightx=1;
        connectPanel.add(cmbLevel, gbc);

        btnConnect = new JButton("Kết Nối Server");
        styleButton(btnConnect, C_CORAL, Color.BLACK);
        gbc.gridx=0; gbc.gridy=1; gbc.gridwidth=2;
        connectPanel.add(btnConnect, gbc);

        connectPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        center.add(connectPanel);
        center.add(Box.createVerticalStrut(10));

        // -- Panel Game (ẩn lúc đầu) --
        panelGame = new JPanel(new GridBagLayout());
        panelGame.setBackground(C_CREAM);
        panelGame.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0,120,0), 2), "  🎲 Bắt Đầu Đoán  ",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Times New Roman", Font.BOLD, 13), new Color(0,100,0)));
        panelGame.setVisible(false);
        panelGame.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

        GridBagConstraints g2 = new GridBagConstraints();
        g2.insets = new Insets(6, 8, 6, 8);
        g2.fill = GridBagConstraints.HORIZONTAL;

        lblRange = makeLabel("Phạm vi: ---");
        lblRange.setFont(new Font("Times New Roman", Font.BOLD, 15));
        lblRange.setForeground(new Color(0, 80, 160));
        g2.gridx=0; g2.gridy=0; g2.gridwidth=2;
        panelGame.add(lblRange, g2);

        lblAttempts = makeLabel("Số lần đoán: 0");
        g2.gridy=1;
        panelGame.add(lblAttempts, g2);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("0%");
        progressBar.setForeground(C_CORAL);
        progressBar.setBackground(Color.BLACK);
        progressBar.setPreferredSize(new Dimension(0, 22));
        g2.gridy=2;
        panelGame.add(progressBar, g2);

        g2.gridy=3; g2.gridwidth=1; g2.weightx=1;
        txtGuess = new JTextField();
        txtGuess.setFont(new Font("Times New Roman", Font.BOLD, 18));
        txtGuess.setHorizontalAlignment(JTextField.CENTER);
        txtGuess.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_CORAL, 2),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        panelGame.add(txtGuess, g2);

        btnSend = new JButton("Đoán ");
        styleButton(btnSend, new Color(50, 150, 50), Color.BLACK);
        g2.gridx=1; g2.weightx=0;
        panelGame.add(btnSend, g2);

        lblFeedback = new JLabel("Nhập số và nhấn Đoán!", SwingConstants.CENTER);
        lblFeedback.setFont(new Font("Times New Roman", Font.BOLD, 16));
        lblFeedback.setOpaque(true);
        lblFeedback.setBackground(C_MINT);
        lblFeedback.setForeground(C_DARK);
        lblFeedback.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        g2.gridx=0; g2.gridy=4; g2.gridwidth=2; g2.weightx=1;
        panelGame.add(lblFeedback, g2);

        center.add(panelGame);
        center.add(Box.createVerticalStrut(10));

        // -- History --
        txtHistory = new JTextArea(8, 1);
        txtHistory.setEditable(false);
        txtHistory.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtHistory.setBackground(new Color(245, 255, 250));
        txtHistory.setForeground(C_DARK);
        txtHistory.setMargin(new Insets(6, 10, 6, 10));
        JScrollPane scrollH = new JScrollPane(txtHistory);
        scrollH.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(C_CORAL, 2), "  Lịch Sử Đoán  ",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Times New Roman", Font.BOLD, 13), C_CORAL));
        center.add(scrollH);

        add(center, BorderLayout.CENTER);

        // ─── EVENTS ────────────────────────────────────────────
        btnConnect.addActionListener(e -> connectToServer());
        btnSend.addActionListener(e -> sendGuess());
        txtGuess.addActionListener(e -> sendGuess());

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { disconnect(); }
        });

        setVisible(true);
    }

    // ═══════════ NETWORK ═══════════════════════════════════════

    private void connectToServer() {
        if (gaming) { disconnect(); return; }
        int level = cmbLevel.getSelectedIndex() + 1;
        try {
            socket = new Socket("localhost", PORT);
            br = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            pw = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            // Gửi level
            pw.println(level);

            // Nhận RANGE
            String line = br.readLine();
            if (line != null && line.startsWith("RANGE|")) {
                String[] parts = line.split("\\|");
                minRange = Integer.parseInt(parts[1]);
                maxRange = Integer.parseInt(parts[2]);
                String lvlName = parts[3];
                guessMin = minRange; guessMax = maxRange;
                lblRange.setText("Phạm vi: " + minRange + " – " + maxRange + "  [" + lvlName + "]");
                progressBar.setMaximum(maxRange - minRange + 1);
                progressBar.setValue(0);
            }

            attempts = 0;
            gaming = true;
            styleButton(btnConnect, new Color(180, 60, 60), Color.BLACK);
            btnConnect.setText("Ngắt Kết Nối");
            cmbLevel.setEnabled(false);
            panelGame.setVisible(true);
            revalidate();
            addHistory("Đã kết nối server – hãy bắt đầu đoán!");
            setFeedback("Nhập số và nhấn Đoán!", C_DARK, C_MINT);
        } catch (IOException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Không kết nối được server!\n" + ex.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sendGuess() {
        if (!gaming) return;
        String text = txtGuess.getText().trim();
        if (text.isEmpty()) return;
        int guess;
        try { guess = Integer.parseInt(text); }
        catch (NumberFormatException ex) {
            setFeedback("Vui lòng nhập một số nguyên!", Color.RED, new Color(255, 240, 240));
            return;
        }
        if (guess < minRange || guess > maxRange) {
            setFeedback("Số nằm ngoài phạm vi " + minRange + " – " + maxRange + "!", Color.RED, new Color(255, 240, 240));
            return;
        }

        txtGuess.setText("");
        attempts++;
        lblAttempts.setText("Số lần đoán: " + attempts);

        try {
            pw.println(guess);
            String resp = br.readLine();
            if (resp == null) { disconnect(); return; }

            if (resp.startsWith("LOW|")) {
                guessMin = Math.max(guessMin, guess + 1);
                updateProgress();
                String hint = resp.substring(4);
                String msg = "Số cần tìm lớn hơn " + guess;
                if (!hint.isEmpty()) msg += "\n" + hint;
                setFeedback(msg, new Color(180, 80, 0), C_PEACH);
                addHistory("Lần " + attempts + ": " + guess + "  →  Nhỏ hơn" + (hint.isEmpty() ? "" : " | " + hint));

            } else if (resp.startsWith("HIGH|")) {
                guessMax = Math.min(guessMax, guess - 1);
                updateProgress();
                String hint = resp.substring(5);
                String msg = "Số cần tìm nhỏ hơn " + guess;
                if (!hint.isEmpty()) msg += "\n" + hint;
                setFeedback(msg, new Color(0, 80, 180), C_CREAM);
                addHistory("Lần " + attempts + ": " + guess + "  →  Lớn hơn" + (hint.isEmpty() ? "" : " | " + hint));

            } else if (resp.startsWith("WIN|")) {
                setFeedback("CHÍNH XÁC! Bạn đoán đúng " + guess + " sau " + attempts + " lần!", new Color(0,120,0), new Color(200,255,200));
                addHistory("Lần " + attempts + ": " + guess + "  →  ĐÚNG RỒI!");
                progressBar.setValue(progressBar.getMaximum());
                progressBar.setString("Đoán đúng! ");
                gaming = false;
                btnSend.setEnabled(false);
                txtGuess.setEnabled(false);
                styleButton(btnConnect, C_CORAL, Color.WHITE);
                btnConnect.setText("Chơi Lại");
                cmbLevel.setEnabled(true);
                disconnect();
            }
        } catch (IOException ex) {
            addHistory("Mất kết nối: " + ex.getMessage());
            disconnect();
        }
    }

    private void disconnect() {
        gaming = false;
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignore) {}
        SwingUtilities.invokeLater(() -> {
            styleButton(btnConnect, C_CORAL, Color.WHITE);
            btnConnect.setText("Kết Nối Server");
            cmbLevel.setEnabled(true);
            btnSend.setEnabled(true);
            txtGuess.setEnabled(true);
            panelGame.setVisible(false);
            txtGuess.setText("");
            attempts = 0;
        });
    }

    private void updateProgress() {
        int range = maxRange - minRange + 1;
        int remaining = guessMax - guessMin + 1;
        int done = range - remaining;
        int pct = (int)(done * 100.0 / range);
        progressBar.setValue(done);
        progressBar.setString("Thu hẹp: ~" + pct + "% phạm vi");
    }

    // ─── UI HELPERS ──────────────────────────────────────────
    private void setFeedback(String msg, Color fg, Color bg) {
        SwingUtilities.invokeLater(() -> {
            lblFeedback.setText("<html><center>" + msg.replace("\n", "<br>") + "</center></html>");
            lblFeedback.setForeground(fg);
            lblFeedback.setBackground(bg);
        });
    }

    private void addHistory(String msg) {
        SwingUtilities.invokeLater(() -> {
            txtHistory.append(msg + "\n");
            txtHistory.setCaretPosition(txtHistory.getDocument().getLength());
        });
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        l.setForeground(C_DARK);
        return l;
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Times New Roman", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bg.darker(), 1),
            BorderFactory.createEmptyBorder(6, 16, 6, 16)));
    }
}
