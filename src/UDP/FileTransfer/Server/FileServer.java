package UDP.FileTransfer.Server;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Server nhận file qua UDP (port 6005)
 * Hỗ trợ nhận từng phần (chunks)
 */
public class FileServer extends JFrame {

    private static final String SAVE_DIR = "received_files";
    private final JTextArea txtLog;
    private final DefaultTableModel tableModel;
    private final JTable fileTable;
    private final JLabel lblStatus;

    public FileServer() {
        setTitle("File Transfer Server - UDP (Port 6005)");
        setSize(620, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitle = new JLabel("SERVER - NHẬN FILE QUA UDP", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0, 51, 153));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        add(lblTitle, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 5, 10));

        String[] columns = {"#", "Tên File", "Kích Thước", "Thời Gian Nhận", "Trạng Thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        fileTable = new JTable(tableModel);
        fileTable.setFont(new Font("Times New Roman", Font.PLAIN, 13));
        fileTable.setRowHeight(24);
        fileTable.getTableHeader().setFont(new Font("Times New Roman", Font.BOLD, 13));
        fileTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        fileTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        fileTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        fileTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        fileTable.getColumnModel().getColumn(4).setPreferredWidth(90);

        fileTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openSelectedFile();
            }
        });

        JScrollPane tableScroll = new JScrollPane(fileTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Danh Sách File Đã Nhận (Double-click để mở)"));

        txtLog = new JTextArea(6, 1);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(txtLog);
        logScroll.setBorder(BorderFactory.createTitledBorder("Nhật Ký"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, logScroll);
        splitPane.setResizeWeight(0.6);
        centerPanel.add(splitPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        lblStatus = new JLabel("  Đang khởi động server...");
        lblStatus.setFont(new Font("Times New Roman", Font.BOLD, 13));
        lblStatus.setForeground(Color.GRAY);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnOpen = new JButton("Mở File Chọn");
        btnOpen.setBackground(new Color(0, 100, 0));
        btnOpen.setForeground(Color.BLACK);
        btnOpen.addActionListener(e -> openSelectedFile());
        JButton btnOpenFolder = new JButton("Mở Thư Mục");
        btnOpenFolder.addActionListener(e -> openSaveFolder());

        btnPanel.add(btnOpenFolder);
        btnPanel.add(btnOpen);
        bottomPanel.add(lblStatus, BorderLayout.CENTER);
        bottomPanel.add(btnPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
        new File(SAVE_DIR).mkdirs();
        new Thread(this::startServer).start();
    }

    private void startServer() {
        try (DatagramSocket socket = new DatagramSocket(6005)) {
            setStatus("Server UDP lắng nghe tại cổng 6005...", new Color(0, 120, 0));
            log("Server khởi động. Thư mục: " + new File(SAVE_DIR).getAbsolutePath());

            byte[] buffer = new byte[61000]; // Đủ chứa gói tin UDP
            FileOutputStream fos = null;
            long fileSize = 0;
            long totalReceived = 0;
            int currentRowIdx = -1;
            String currentFileName = null;

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                // Nếu đây là dữ liệu text (HEADER hoac END)
                String textData = null;
                try {
                    textData = new String(packet.getData(), 0, packet.getLength(), "UTF-8");
                } catch (UnsupportedEncodingException e) {}

                if (textData != null && textData.startsWith("HEADER|")) {
                    // Cú pháp: HEADER|tên_file|kích_thước
                    String[] parts = textData.split("\\|");
                    if (parts.length >= 3) {
                        String originalName = parts[1];
                        fileSize = Long.parseLong(parts[2]);
                        totalReceived = 0;
                        currentFileName = originalName;

                        File saveFile = new File(SAVE_DIR, originalName);
                        if (saveFile.exists()) {
                            String ts = new SimpleDateFormat("HHmmss").format(new Date());
                            String base = originalName.contains(".") ? originalName.substring(0, originalName.lastIndexOf('.')) : originalName;
                            String ext  = originalName.contains(".") ? originalName.substring(originalName.lastIndexOf('.')) : "";
                            saveFile = new File(SAVE_DIR, base + "_" + ts + ext);
                            currentFileName = saveFile.getName();
                        }

                        fos = new FileOutputStream(saveFile);
                        log("Bắt đầu nhận file: " + currentFileName + " (" + formatSize(fileSize) + ")");
                        setStatus("Đang nhận file...", new Color(200, 100, 0));

                        // Cập nhật bảng
                        currentRowIdx = tableModel.getRowCount();
                        String timeStr = new SimpleDateFormat("HH:mm:ss dd/MM").format(new Date());
                        int fRowIdx = currentRowIdx;
                        String fName = currentFileName;
                        long fSize = fileSize;
                        SwingUtilities.invokeLater(() ->
                            tableModel.addRow(new Object[]{fRowIdx + 1, fName, formatSize(fSize), timeStr, "Đang nhận..."})
                        );

                        // Gửi ACK để Client bắt đầu gửi
                        String ack = "OK";
                        socket.send(new DatagramPacket(ack.getBytes(), ack.length(), packet.getAddress(), packet.getPort()));
                    }
                } else if (textData != null && textData.equals("END")) {
                    if (fos != null) {
                        fos.close();
                        fos = null;
                        log("Hoàn tất nhận file: " + currentFileName);
                        setStatus("Sẵn sàng nhận file tiếp theo...", new Color(0, 120, 0));
                        int fRowIdx = currentRowIdx;
                        SwingUtilities.invokeLater(() -> {
                            if (fRowIdx >= 0) {
                                tableModel.setValueAt("Hoàn tất", fRowIdx, 4);
                                fileTable.repaint();
                            }
                        });
                    }
                } else {
                    // Dữ liệu file nhị phân
                    if (fos != null) {
                        fos.write(packet.getData(), 0, packet.getLength());
                        totalReceived += packet.getLength();
                    }
                }
            }
        } catch (Exception e) {
            log("Lỗi Server: " + e.getMessage());
        }
    }

    private void openSelectedFile() {
        int row = fileTable.getSelectedRow();
        if (row < 0) return;
        String status = (String) tableModel.getValueAt(row, 4);
        if (!"Hoàn tất".equals(status)) return;
        String fName = (String) tableModel.getValueAt(row, 1);
        File f = new File(SAVE_DIR, fName);
        if (f.exists()) {
            try { Desktop.getDesktop().open(f); } catch (IOException ex) {}
        }
    }

    private void openSaveFolder() {
        try { Desktop.getDesktop().open(new File(SAVE_DIR).getAbsoluteFile()); } catch (IOException ex) {}
    }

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

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.2f MB", bytes / (1024.0 * 1024));
    }
}
