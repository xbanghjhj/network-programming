package TCP.GuessNumber.Server;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.*;

/**
 * Server Đoán Số - TCP (Port 5000)
 * - Level Dễ  : 1 – 20
 * - Level TB  : 21 – 100
 * - Level Khó : 101 – 999 (có gợi ý sau 5 lần sai)
 */
public class GuessServer extends JFrame {

    private static final int PORT = 5000;

    // Palette
    private static final Color C_MINT   = new Color(0xCC, 0xFF, 0xFF);   // #CCFFFF
    private static final Color C_CORAL  = new Color(240, 128, 128);
    private static final Color C_CREAM  = new Color(250, 250, 210);
    private static final Color C_PEACH  = new Color(255, 218, 185);
    private static final Color C_DARK   = new Color(60, 60, 80);

    private final JTextArea txtLog;
    private final JLabel    lblStatus;
    private final JLabel    lblSecret;
    private final JLabel    lblAttempts;
    private ServerSocket    serverSocket;
    private boolean         running = false;

    public GuessServer() {
        setTitle("Guess Number Server – TCP (Port " + PORT + ")");
        setSize(640, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        getContentPane().setBackground(C_MINT);

        // ─── HEADER ───────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(C_CORAL);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel lblTitle = new JLabel("SERVER – ĐOÁN SỐ (TCP)", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 22));
        lblTitle.setForeground(Color.BLACK);
        header.add(lblTitle, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ─── INFO PANEL ───────────────────────────────────────
        JPanel infoPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        infoPanel.setBackground(C_MINT);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(6, 14, 4, 14));

        lblSecret   = makeInfoLabel("Số bí mật: ---", C_PEACH);
        lblAttempts = makeInfoLabel("Lượt đoán: 0",   C_CREAM);
        lblStatus   = makeInfoLabel("Chưa kết nối",   C_CORAL);

        infoPanel.add(lblSecret);
        infoPanel.add(lblAttempts);
        infoPanel.add(lblStatus);
        add(infoPanel, BorderLayout.CENTER);

        // ─── LOG ──────────────────────────────────────────────
        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtLog.setBackground(new Color(245, 255, 250));
        txtLog.setForeground(C_DARK);
        txtLog.setMargin(new Insets(8, 10, 8, 10));
        JScrollPane scroll = new JScrollPane(txtLog);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(C_CORAL, 2), "  Nhật Ký Server  ",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Times New Roman", Font.BOLD, 14), C_CORAL));
        scroll.setPreferredSize(new Dimension(600, 280));

        JPanel logWrap = new JPanel(new BorderLayout());
        logWrap.setBackground(C_MINT);
        logWrap.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        logWrap.add(scroll, BorderLayout.CENTER);
        add(logWrap, BorderLayout.SOUTH);

        // ─── WINDOW CLOSE ──────────────────────────────────────
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                running = false;
                try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignore) {}
            }
        });

        setVisible(true);
        startServer();
    }

    // ═══════════════════════════════════════════════════════════
    //   NETWORK
    // ═══════════════════════════════════════════════════════════
    private void startServer() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                serverSocket.setReuseAddress(true);
                running = true;
                setStatus("Đang lắng nghe cổng " + PORT + "...", C_DARK);
                log("Server khởi động thành công – cổng " + PORT);

                while (running) {
                    Socket client = serverSocket.accept();
                    log("Client kết nối: " + client.getInetAddress().getHostAddress());
                    new Thread(() -> handleClient(client)).start();
                }
            } catch (IOException e) {
                if (running) log("Lỗi server: " + e.getMessage());
            }
        }).start();
    }

    private void handleClient(Socket socket) {
        try (BufferedReader  br  = new BufferedReader(new InputStreamReader(socket.getInputStream(),  "UTF-8"));
             PrintWriter     pw  = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)) {

            // 1) Nhận chọn level từ client
            String levelStr = br.readLine();
            if (levelStr == null) return;
            int level = Integer.parseInt(levelStr.trim());

            int min, max;
            String levelName;
            switch (level) {
                case 1 -> {
                    min = 1;
                    max = 20;
                    levelName = "Dễ";
                }
                case 2 -> {
                    min = 21;
                    max = 100;
                    levelName = "Trung Bình";
                }
                default -> {
                    min = 101;
                    max = 999;
                    levelName = "Khó";
                }
            }

            int secret = new Random().nextInt(max - min + 1) + min;
            int attempts = 0;

            updateSecret(secret);
            log("Số bí mật [Level " + levelName + "]: " + secret + "  (" + min + " – " + max + ")");
            setStatus("Đang chơi – Level " + levelName, new Color(0, 100, 0));

            // Gửi thông tin range cho client
            pw.println("RANGE|" + min + "|" + max + "|" + levelName);

            // 2) Vòng lắng nghe đoán số
            while (true) {
                String line = br.readLine();
                if (line == null) break;

                int guess;
                try { guess = Integer.parseInt(line.trim()); }
                catch (NumberFormatException ex) { pw.println("ERR|Số không hợp lệ!"); continue; }

                attempts++;
                updateAttempts(attempts);
                log("Lần " + attempts + ": client đoán " + guess);

                if (guess < secret) {
                    String hint = (level == 3 && attempts > 5) ? buildHint(secret, attempts) : "";
                    pw.println("LOW|" + hint);
                } else if (guess > secret) {
                    String hint = (level == 3 && attempts > 5) ? buildHint(secret, attempts) : "";
                    pw.println("HIGH|" + hint);
                } else {
                    pw.println("WIN|" + attempts);
                    log("Client đoán đúng sau " + attempts + " lần!");
                    setStatus("Đang lắng nghe cổng " + PORT + "...", C_DARK);
                    break;
                }
            }

        } catch (Exception e) {
            log("Ngắt kết nối: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignore) {}
            setStatus("Đang lắng nghe cổng " + PORT + "...", C_DARK);
            updateSecret(-1);
            updateAttempts(0);
        }
    }

    // ═══════════════════════════════════════════════════════════
    //   GỢI Ý (LEVEL KHÓ)
    // ═══════════════════════════════════════════════════════════
    private String buildHint(int n, int attempt) {
        // attempt 6 = gợi ý 1: chẵn/lẻ
        // attempt 7 = gợi ý 2: chia hết cho số nào
        // attempt 8+ = gợi ý 3: số đặc biệt
        int hintIdx = attempt - 5; // 1,2,3,...
        StringBuilder sb = new StringBuilder("Gợi ý: ");
        switch (Math.min(hintIdx, 3)) {
            case 1 -> sb.append(n % 2 == 0 ? "Số đó là số CHẴN" : "Số đó là số LẺ");
            case 2 -> sb.append("Chia hết cho: ").append(getDivisors(n));
            default -> sb.append(getSpecialProps(n));
        }
        return sb.toString();
    }

    private String getDivisors(int n) {
        java.util.List<Integer> divs = new ArrayList<>();
        for (int i = 2; i <= n / 2; i++) if (n % i == 0) divs.add(i);
        return divs.isEmpty() ? "không có (là số nguyên tố)" : divs.toString();
    }

    private String getSpecialProps(int n) {
        java.util.List<String> props = new ArrayList<>();
        if (isPrime(n))        props.add("số nguyên tố");
        if (isPerfect(n))      props.add("số hoàn hảo");
        if (isArmstrong(n))    props.add("số Armstrong");
        if (isPalindrome(n))   props.add("số Palindrome");
        if (isSquare(n))       props.add("số chính phương");
        if (isCube(n))         props.add("số lập phương");
        return props.isEmpty() ? "Không thuộc nhóm số đặc biệt nào" : "Thuộc nhóm: " + String.join(", ", props);
    }

    private boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; i * i <= n; i++) if (n % i == 0) return false;
        return true;
    }
    private boolean isPerfect(int n) {
        if (n < 2) return false;
        int s = 1; for (int i = 2; i * i <= n; i++) { if (n % i == 0) { s += i; if (i != n / i) s += n / i; } }
        return s == n;
    }
    private boolean isArmstrong(int n) {
        String s = String.valueOf(n); int k = s.length(), sum = 0;
        for (char c : s.toCharArray()) sum += (int) Math.pow(c - '0', k);
        return sum == n;
    }
    private boolean isPalindrome(int n) { String s = String.valueOf(n); return s.equals(new StringBuilder(s).reverse().toString()); }
    private boolean isSquare(int n) { int r = (int) Math.round(Math.sqrt(n)); return r * r == n; }
    private boolean isCube(int n) { int r = (int) Math.round(Math.cbrt(n)); return r * r * r == n; }

    // ═══════════════════════════════════════════════════════════
    //   UI HELPERS
    // ═══════════════════════════════════════════════════════════
    private JLabel makeInfoLabel(String text, Color bg) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Times New Roman", Font.BOLD, 14));
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setForeground(C_DARK);
        lbl.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_CORAL, 1),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return lbl;
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            txtLog.append(msg + "\n");
            txtLog.setCaretPosition(txtLog.getDocument().getLength());
        });
    }
    private void setStatus(String msg, Color color) {
        SwingUtilities.invokeLater(() -> { lblStatus.setText(msg); lblStatus.setForeground(color); });
    }
    private void updateSecret(int s) {
        SwingUtilities.invokeLater(() -> lblSecret.setText(s < 0 ? "Số bí mật: ---" : "Số bí mật: " + s));
    }
    private void updateAttempts(int a) {
        SwingUtilities.invokeLater(() -> lblAttempts.setText("Lượt đoán: " + a));
    }
}
