package TCP.FileTransfer.Server;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FileServer extends JFrame {
    private static final String SAVE_DIR = "received_files";
    private final JTextArea txtLog;
    private final DefaultTableModel tableModel;
    private final JTable fileTable;
    private final JLabel lblStatus;
    private ServerSocket serverSocket;
    private boolean isRunning = false;

    public FileServer() {
        setTitle("File Transfer Server - TCP (Port 6006)");
        setSize(620, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitle = new JLabel("SERVER - NHẬN FILE QUA TCP", SwingConstants.CENTER);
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
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                isRunning = false;
                try {
                    if (serverSocket != null) serverSocket.close();
                } catch (IOException ex) {}
            }
        });
    }

    private void startServer() {
        try {
            serverSocket = new ServerSocket(6006);
            isRunning = true;
            setStatus("Server TCP lắng nghe tại cổng 6006...", new Color(0, 120, 0));
            log("Server khởi động. Thư mục: " + new File(SAVE_DIR).getAbsolutePath());
            
            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (Exception e) {
            if (isRunning) log("Lỗi Server: " + e.getMessage());
        }
    }
    
    private void handleClient(Socket socket) {
        try (DataInputStream dis = new DataInputStream(socket.getInputStream());
             DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {
             
            String fileName = dis.readUTF();
            long fileSize = dis.readLong();
            
            File saveFile = new File(SAVE_DIR, fileName);
            if (saveFile.exists()) {
                String ts = new SimpleDateFormat("HHmmss").format(new Date());
                String base = fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf('.')) : fileName;
                String ext  = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.')) : "";
                saveFile = new File(SAVE_DIR, base + "_" + ts + ext);
            }
            
            String currentFileName = saveFile.getName();
            log("Bắt đầu nhận file: " + currentFileName + " (" + formatSize(fileSize) + ") từ " + socket.getInetAddress());
            setStatus("Đang nhận file...", new Color(200, 100, 0));
            
            int rowIdx = tableModel.getRowCount();
            String timeStr = new SimpleDateFormat("HH:mm:ss dd/MM").format(new Date());
            SwingUtilities.invokeLater(() ->
                tableModel.addRow(new Object[]{rowIdx + 1, currentFileName, formatSize(fileSize), timeStr, "Đang nhận..."})
            );
            
            // Gửi ACK
            dos.writeUTF("OK");
            
            try (FileOutputStream fos = new FileOutputStream(saveFile)) {
                byte[] buffer = new byte[8192];
                int read;
                long totalReceived = 0;
                while (totalReceived < fileSize && (read = dis.read(buffer, 0, (int) Math.min(buffer.length, fileSize - totalReceived))) != -1) {
                    fos.write(buffer, 0, read);
                    totalReceived += read;
                }
            }
            
            log("Hoàn tất nhận file: " + currentFileName);
            setStatus("Sẵn sàng nhận file tiếp theo...", new Color(0, 120, 0));
            SwingUtilities.invokeLater(() -> {
                tableModel.setValueAt("Hoàn tất", rowIdx, 4);
                fileTable.repaint();
            });
            dos.writeUTF("DONE");
             
        } catch (Exception e) {
            log("Lỗi nhận file: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignore) {}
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
