
package UDP.Time.Server;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server đồng bộ thời gian theo giao thức NTP-like qua UDP (port 6001).
 *
 * GIAO THỨC:
 *   Client  →  Server : "SYNC|t1"         (t1 = thời điểm client gửi, ms)
 *   Server  →  Client : "SYNC_REPLY|t2|t3" (t2 = thời điểm server nhận, t3 = thời điểm server gửi)
 *
 * @author xuan bang
 */
public class TimeServer extends JFrame {

    private final JLabel lblServerClock;
    private final JTextArea txtLog;
    private final DefaultTableModel tableModel;
    private DatagramSocket socket;

    // Lưu thống kê các client: địa chỉ → [số lần sync, offset trung bình]
    private final Map<String, long[]> clientStats = new ConcurrentHashMap<>();

    private static final SimpleDateFormat SDF = new SimpleDateFormat("HH:mm:ss.SSS");
    private static final SimpleDateFormat SDF_DISPLAY = new SimpleDateFormat("HH:mm:ss  dd/MM/yyyy");

    public TimeServer() {
        setTitle("Time Sync Server - NTP over UDP (Port 6001)");
        setSize(620, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // ===== HEADER =====
        JLabel lblTitle = new JLabel("SERVER - ĐỒNG BỘ THỜI GIAN NTP (UDP)", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0, 51, 153));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(12, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        // ===== ĐỒNG HỒ SERVER (CHUẨN) =====
        lblServerClock = new JLabel(SDF_DISPLAY.format(new Date()), SwingConstants.CENTER);
        lblServerClock.setFont(new Font("Monospaced", Font.BOLD, 30));
        lblServerClock.setForeground(new Color(0, 80, 0));
        lblServerClock.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(5, 20, 5, 20),
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(0, 80, 0), 2, true),
                        "Đồng Hồ Chuẩn (Server)")));

        // ===== BẢNG THỐNG KÊ CLIENT =====
        String[] cols = {"Client", "Số lần Sync", "RTT gần nhất (ms)", "Offset gần nhất (ms)", "Lần sync cuối"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setFont(new Font("Times New Roman", Font.PLAIN, 13));
        table.setRowHeight(22);
        table.getTableHeader().setFont(new Font("Times New Roman", Font.BOLD, 13));
        table.getColumnModel().getColumn(0).setPreferredWidth(130);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Thống Kê Client Đã Đồng Bộ"));

        // ===== LOG =====
        txtLog = new JTextArea(7, 1);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(txtLog);
        logScroll.setBorder(BorderFactory.createTitledBorder("Nhật Ký"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, logScroll);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(5);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        centerPanel.add(lblServerClock, BorderLayout.NORTH);
        centerPanel.add(splitPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JLabel footer = new JLabel(
            "  Giao thức: Client gửi t1 → Server phản hồi t2,t3 → Client tính offset = ((t2-t1)+(t3-t4))/2",
            SwingConstants.LEFT);
        footer.setFont(new Font("Times New Roman", Font.ITALIC, 11));
        footer.setForeground(Color.GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 5, 8, 5));
        add(footer, BorderLayout.SOUTH);

        setVisible(true);

        // Cập nhật đồng hồ server mỗi 100ms
        new javax.swing.Timer(100, e ->
            lblServerClock.setText(SDF_DISPLAY.format(new Date()))
        ).start();

        // Lắng nghe yêu cầu sync từ client
        new Thread(this::startServer).start();
    }

    private void startServer() {
        try {
            socket = new DatagramSocket(6001);
            log("Server NTP đang lắng nghe cổng 6001...");
            log("Sẵn sàng nhận yêu cầu đồng bộ thời gian từ Client.\n");

            byte[] buf = new byte[256];
            while (true) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);

                // Ghi nhận t2 ngay khi nhận được (quan trọng!)
                long t2 = System.currentTimeMillis();

                String msg = new String(packet.getData(), 0, packet.getLength(), "UTF-8").trim();
                InetAddress clientAddr = packet.getAddress();
                int clientPort = packet.getPort();
                String clientKey = clientAddr.getHostAddress() + ":" + clientPort;

                // Xử lý yêu cầu SYNC
                if (msg.startsWith("SYNC|")) {
                    long t1 = Long.parseLong(msg.substring(5));

                    // t3 = thời điểm server chuẩn bị gửi (sau xử lý)
                    long t3 = System.currentTimeMillis();

                    // Gửi phản hồi: "SYNC_REPLY|t2|t3"
                    String reply = "SYNC_REPLY|" + t2 + "|" + t3;
                    byte[] replyData = reply.getBytes("UTF-8");
                    socket.send(new DatagramPacket(replyData, replyData.length, clientAddr, clientPort));

                    // Ước tính RTT và offset phía server (tham khảo)
                    long rtt = t3 - t1;  // Ước tính thô
                    log(String.format("[%s] SYNC ← %s | t1=%s | t2=%s | t3=%s | RTT≈%dms",
                            SDF.format(new Date()), clientKey,
                            SDF.format(new Date(t1)), SDF.format(new Date(t2)), SDF.format(new Date(t3)),
                            rtt));

                    // Cập nhật bảng thống kê
                    updateClientTable(clientKey, rtt, t2 - t1);
                }
            }
        } catch (Exception e) {
            log("Lỗi Server: " + e.getMessage());
        }
    }

    /** Cập nhật hoặc thêm mới hàng thống kê cho một client */
    private void updateClientTable(String clientKey, long rtt, long offsetEstimate) {
        long[] stats = clientStats.compute(clientKey, (k, v) -> {
            if (v == null) return new long[]{1, rtt, offsetEstimate};
            v[0]++; v[1] = rtt; v[2] = offsetEstimate;
            return v;
        });

        String timeStr = SDF.format(new Date());
        SwingUtilities.invokeLater(() -> {
            // Tìm hàng đã có của client này
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (clientKey.equals(tableModel.getValueAt(i, 0))) {
                    tableModel.setValueAt(stats[0],           i, 1);
                    tableModel.setValueAt(stats[1] + " ms",   i, 2);
                    tableModel.setValueAt(stats[2] + " ms",   i, 3);
                    tableModel.setValueAt(timeStr,             i, 4);
                    return;
                }
            }
            // Thêm mới nếu chưa có
            tableModel.addRow(new Object[]{
                clientKey, stats[0], stats[1] + " ms", stats[2] + " ms", timeStr
            });
        });
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            txtLog.append(msg + "\n");
            txtLog.setCaretPosition(txtLog.getDocument().getLength());
        });
    }
}
