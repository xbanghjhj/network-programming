
package UDP.Time.Client;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

/**
 * Client đồng bộ thời gian theo giao thức NTP-like qua UDP (port 6001).
 *
 * THUẬT TOÁN:
 *   1. Client lưu t1 = System.currentTimeMillis() (thời điểm gửi yêu cầu)
 *   2. Gửi gói "SYNC|t1" đến Server
 *   3. Server nhận tại t2, gửi lại "SYNC_REPLY|t2|t3" (t3 = thời điểm server gửi phản hồi)
 *   4. Client nhận, ghi t4 = System.currentTimeMillis()
 *   5. Tính offset = ((t2 - t1) + (t3 - t4)) / 2
 *   6. Thời gian đồng bộ = System.currentTimeMillis() + offset
 *
 * MÔ PHỎNG:
 *   - Mỗi client có một "simulatedClockOffset" ngẫu nhiên (±1000~8000ms) 
 *     để giả lập đồng hồ máy con bị sai lệch so với thực tế.
 *
 * @author xuan bang
 */
public class TimeClient extends JFrame {

    // ===== Mô phỏng đồng hồ máy con bị lệch (giả lập) =====
    // Giá trị ngẫu nhiên từ -8000ms đến +8000ms (âm = chậm, dương = nhanh)
    private final long simulatedClockOffset;

    // Offset tính toán được theo giao thức NTP
    private volatile long ntpOffset = 0;

    // Độ trễ mạng RTT gần nhất (ms)
    private volatile long lastRtt = 0;

    // Số lần đã đồng bộ thành công
    private volatile int syncCount = 0;

    private DatagramSocket socket;
    private boolean running = false;

    // ===== UI =====
    private final JLabel lblLocalClock;    // Đồng hồ máy con (bị lệch, chưa sync)
    private final JLabel lblSyncedClock;   // Đồng hồ sau khi đồng bộ
    private final JLabel lblOffset;        // Offset tính được
    private final JLabel lblRtt;           // RTT
    private final JLabel lblSyncCount;     // Số lần sync
    private final JLabel lblStatus;        // Trạng thái
    private final JTextArea txtLog;
    private final JButton btnSync;
    private final JButton btnAutoSync;

    private static final SimpleDateFormat SDF = new SimpleDateFormat("HH:mm:ss.SSS  dd/MM/yyyy");

    public TimeClient() {
        // Tạo sai lệch giả lập: ngẫu nhiên ±1000ms đến ±8000ms
        Random rnd = new Random();
        simulatedClockOffset = (rnd.nextBoolean() ? 1 : -1) * (1000L + rnd.nextInt(7000));

        setTitle("Time Sync Client - NTP/UDP  [Sai lệch mô phỏng: "
                + (simulatedClockOffset > 0 ? "+" : "") + simulatedClockOffset + " ms]");
        setSize(580, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // ===== HEADER =====
        JLabel lblTitle = new JLabel("CLIENT - ĐỒNG BỘ THỜI GIAN NTP (UDP)", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 17));
        lblTitle.setForeground(new Color(0, 100, 0));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(12, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        // ===== PANEL TRUNG TÂM =====
        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));

        // --- Panel đồng hồ ---
        JPanel clockPanel = new JPanel(new GridLayout(2, 1, 0, 6));

        // Đồng hồ máy con (bị lệch)
        lblLocalClock = new JLabel("--:--:--.---  --/--/----", SwingConstants.CENTER);
        lblLocalClock.setFont(new Font("Monospaced", Font.BOLD, 18));
        lblLocalClock.setForeground(new Color(180, 40, 0));
        lblLocalClock.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(3, 5, 3, 5),
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(180, 40, 0), 2, true),
                        "! Đồng Hồ Máy Con (Chưa Đồng Bộ - Bị Lệch "
                        + (simulatedClockOffset > 0 ? "+" : "") + simulatedClockOffset + "ms)")));
        clockPanel.add(lblLocalClock);

        // Đồng hồ sau đồng bộ
        lblSyncedClock = new JLabel("--:--:--.---  --/--/----", SwingConstants.CENTER);
        lblSyncedClock.setFont(new Font("Monospaced", Font.BOLD, 18));
        lblSyncedClock.setForeground(new Color(0, 100, 0));
        lblSyncedClock.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(3, 5, 3, 5),
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(0, 100, 0), 2, true),
                        "Đồng Hồ Sau Khi Đồng Bộ (NTP)")));
        clockPanel.add(lblSyncedClock);

        // --- Panel thống kê ---
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 10, 6));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Thông Số Đồng Bộ"));

        Font statFont = new Font("Times New Roman", Font.PLAIN, 13);
        Font statValFont = new Font("Monospaced", Font.BOLD, 14);

        lblOffset    = createStatLabel("offset = ?", statValFont, new Color(0, 0, 180));
        lblRtt       = createStatLabel("RTT = ?", statValFont, new Color(0, 0, 180));
        lblSyncCount = createStatLabel("Đã sync: 0 lần", statValFont, new Color(0, 100, 0));

        statsPanel.add(makeLabelledBox("Offset (ms):",     statFont, lblOffset));
        statsPanel.add(makeLabelledBox("RTT (ms):",        statFont, lblRtt));
        statsPanel.add(makeLabelledBox("Số lần đồng bộ:", statFont, lblSyncCount));

        // Dòng công thức
        JLabel lblFormula = new JLabel(
            "  Công thức: offset = ((t2 - t1) + (t3 - t4)) / 2   |   Giờ sync = giờ hiện tại + offset",
            SwingConstants.LEFT);
        lblFormula.setFont(new Font("Times New Roman", Font.ITALIC, 12));
        lblFormula.setForeground(new Color(80, 80, 80));

        statsPanel.add(lblFormula);
        statsPanel.add(new JLabel()); statsPanel.add(new JLabel());

        // --- Log ---
        txtLog = new JTextArea(6, 1);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(txtLog);
        logScroll.setBorder(BorderFactory.createTitledBorder("Nhật Ký Đồng Bộ"));

        centerPanel.add(clockPanel, BorderLayout.NORTH);
        centerPanel.add(statsPanel, BorderLayout.CENTER);
        centerPanel.add(logScroll, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        // ===== BUTTONS =====
        JPanel btnPanel = new JPanel(new BorderLayout(10, 0));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        lblStatus = new JLabel("  Chưa kết nối", SwingConstants.LEFT);
        lblStatus.setFont(new Font("Times New Roman", Font.BOLD, 13));
        lblStatus.setForeground(Color.GRAY);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnSync = new JButton("Đồng Bộ Ngay");
        btnAutoSync = new JButton("Tự Động (3s)");
        JButton btnDisconnect = new JButton("Ngắt Kết Nối");

        btnSync.setFont(new Font("Times New Roman", Font.BOLD, 13));
        btnSync.setBackground(new Color(0, 80, 160));
        btnSync.setForeground(Color.BLACK);
        btnSync.setEnabled(false);

        btnAutoSync.setFont(new Font("Times New Roman", Font.BOLD, 13));
        btnAutoSync.setBackground(new Color(0, 100, 0));
        btnAutoSync.setForeground(Color.BLACK);
        btnAutoSync.setEnabled(false);

        btnDisconnect.setFont(new Font("Times New Roman", Font.PLAIN, 13));

        btnRow.add(btnDisconnect);
        btnRow.add(btnSync);
        btnRow.add(btnAutoSync);

        btnPanel.add(lblStatus, BorderLayout.CENTER);
        btnPanel.add(btnRow, BorderLayout.EAST);
        add(btnPanel, BorderLayout.SOUTH);

        // ===== SỰ KIỆN =====
        btnSync.addActionListener(e -> new Thread(this::doSync).start());
        btnAutoSync.addActionListener(e -> toggleAutoSync());
        btnDisconnect.addActionListener(e -> disconnect());

        // Tự động kết nối khi mở
        connect();

        // Cập nhật đồng hồ cục bộ (bị lệch) mỗi 100ms
        new javax.swing.Timer(100, e -> updateClocks()).start();

        setVisible(true);
    }

    /** Cập nhật hiển thị 2 đồng hồ */
    private void updateClocks() {
        long now = System.currentTimeMillis();
        // Đồng hồ máy con: cộng sai lệch giả lập
        lblLocalClock.setText(SDF.format(new Date(now + simulatedClockOffset)));
        // Đồng hồ đã sync: cộng offset NTP tính được
        if (syncCount > 0) {
            lblSyncedClock.setText(SDF.format(new Date(now + ntpOffset)));
        }
    }

    /** Kết nối tới server UDP */
    private void connect() {
        new Thread(() -> {
            try {
                socket = new DatagramSocket();
                socket.setSoTimeout(5000);
                running = true;
                setStatus("Đã kết nối tới Server localhost:6001", new Color(0, 100, 0));
                log("Kết nối sẵn sàng. Nhấn 'Đồng Bộ Ngay' để đồng bộ lần đầu.");
                log("Sai lệch đồng hồ mô phỏng: "
                        + (simulatedClockOffset > 0 ? "+" : "")
                        + simulatedClockOffset + " ms\n");
                SwingUtilities.invokeLater(() -> {
                    btnSync.setEnabled(true);
                    btnAutoSync.setEnabled(true);
                });
                // Đồng bộ lần đầu ngay
                doSync();
            } catch (SocketException e) {
                setStatus("Lỗi kết nối: " + e.getMessage(), Color.RED);
            }
        }).start();
    }

    /**
     * Thực hiện một lần đồng bộ NTP:
     *   1. Ghi t1, gửi "SYNC|t1"
     *   2. Chờ nhận "SYNC_REPLY|t2|t3"
     *   3. Ghi t4, tính offset
     */
    private void doSync() {
        if (socket == null || socket.isClosed()) return;
        try {
            // ---- t1: thời điểm client gửi ----
            long t1 = System.currentTimeMillis();

            String request = "SYNC|" + t1;
            byte[] sendData = request.getBytes("UTF-8");
            socket.send(new DatagramPacket(sendData, sendData.length,
                    InetAddress.getByName("localhost"), 6001));

            // ---- Chờ nhận phản hồi ----
            byte[] buf = new byte[256];
            DatagramPacket recvPkt = new DatagramPacket(buf, buf.length);
            socket.receive(recvPkt);

            // ---- t4: thời điểm client nhận ----
            long t4 = System.currentTimeMillis();

            String reply = new String(recvPkt.getData(), 0, recvPkt.getLength(), "UTF-8").trim();
            if (!reply.startsWith("SYNC_REPLY|")) return;

            // Parse t2 và t3 từ server
            String[] parts = reply.split("\\|");
            long t2 = Long.parseLong(parts[1]);
            long t3 = Long.parseLong(parts[2]);

            // ---- Tính toán ----
            long rtt    = (t4 - t1) - (t3 - t2);   // Thời gian truyền mạng thuần
            long offset = ((t2 - t1) + (t3 - t4)) / 2;
            ntpOffset = offset;
            lastRtt   = rtt;
            syncCount++;

            // ---- Cập nhật UI ----
            final long finalOffset = offset;
            final long finalRtt    = rtt;
            final int  finalCount  = syncCount;
            SwingUtilities.invokeLater(() -> {
                lblOffset.setText((finalOffset >= 0 ? "+" : "") + finalOffset + " ms");
                lblOffset.setForeground(Math.abs(finalOffset) > 1000
                        ? new Color(180, 40, 0) : new Color(0, 100, 0));
                lblRtt.setText(finalRtt + " ms");
                lblSyncCount.setText("Đã sync: " + finalCount + " lần");
                lblSyncedClock.setText(SDF.format(new Date(System.currentTimeMillis() + finalOffset)));
            });

            // ---- Ghi log chi tiết ----
            log(String.format(
                "=== SYNC #%d ===\n" +
                "  t1 (Client gửi)    : %s\n" +
                "  t2 (Server nhận)   : %s\n" +
                "  t3 (Server gửi)    : %s\n" +
                "  t4 (Client nhận)   : %s\n" +
                "  RTT                : %d ms\n" +
                "  Offset NTP         : %d ms  ← offset = ((t2-t1)+(t3-t4))/2\n" +
                "  Sai lệch giả lập   : %d ms\n" +
                "  Giờ chuẩn sau sync : %s\n",
                syncCount,
                new SimpleDateFormat("HH:mm:ss.SSS").format(new Date(t1)),
                new SimpleDateFormat("HH:mm:ss.SSS").format(new Date(t2)),
                new SimpleDateFormat("HH:mm:ss.SSS").format(new Date(t3)),
                new SimpleDateFormat("HH:mm:ss.SSS").format(new Date(t4)),
                finalRtt, finalOffset, simulatedClockOffset,
                new SimpleDateFormat("HH:mm:ss.SSS").format(new Date(t4 + offset))
            ));
            setStatus("Đồng bộ thành công  |  Offset: "
                    + (offset >= 0 ? "+" : "") + offset + " ms  |  RTT: " + rtt + " ms",
                    new Color(0, 100, 0));

        } catch (SocketTimeoutException e) {
            log("Hết thời gian chờ! Server chưa khởi động?");
            setStatus("Lỗi: Hết thời gian chờ phản hồi từ Server!", Color.RED);
        } catch (IOException | NumberFormatException e) {
            log("Lỗi đồng bộ: " + e.getMessage());
        }
    }

    private javax.swing.Timer autoTimer;

    /** Bật/tắt chế độ tự động đồng bộ mỗi 3 giây */
    private void toggleAutoSync() {
        if (autoTimer != null && autoTimer.isRunning()) {
            autoTimer.stop();
            autoTimer = null;
            btnAutoSync.setText("Tự Động (3s)");
            btnAutoSync.setBackground(new Color(0, 100, 0));
            log("Đã tắt tự động đồng bộ.");
        } else {
            autoTimer = new javax.swing.Timer(3000, e -> new Thread(this::doSync).start());
            autoTimer.start();
            btnAutoSync.setText("Dừng Tự Động");
            btnAutoSync.setBackground(new Color(180, 40, 0));
            log("Bật tự động đồng bộ mỗi 3 giây.");
        }
    }

    private void disconnect() {
        running = false;
        if (autoTimer != null) autoTimer.stop();
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (Exception ignored) {}
        log("Đã ngắt kết nối.");
        setStatus("Đã ngắt kết nối.", Color.GRAY);
        SwingUtilities.invokeLater(() -> {
            btnSync.setEnabled(false);
            btnAutoSync.setEnabled(false);
        });
    }

    // ===== HELPER =====

    private void setStatus(String msg, Color color) {
        SwingUtilities.invokeLater(() -> {
            lblStatus.setText("  " + msg);
            lblStatus.setForeground(color);
        });
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            txtLog.append(msg + "\n");
            txtLog.setCaretPosition(txtLog.getDocument().getLength());
        });
    }

    private JLabel createStatLabel(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(font);
        lbl.setForeground(color);
        return lbl;
    }

    private JPanel makeLabelledBox(String labelText, Font labelFont, JLabel valueLabel) {
        JPanel p = new JPanel(new BorderLayout(2, 2));
        p.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));
        JLabel lbl = new JLabel(labelText, SwingConstants.CENTER);
        lbl.setFont(labelFont);
        p.add(lbl, BorderLayout.NORTH);
        p.add(valueLabel, BorderLayout.CENTER);
        return p;
    }
}
