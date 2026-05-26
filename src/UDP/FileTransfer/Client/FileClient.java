package UDP.FileTransfer.Client;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

/**
 * Client gửi file qua UDP (port 6005)
 */
public class FileClient extends JFrame {

    private final JTextArea txtLog;
    private final JProgressBar progressBar;
    private final JLabel lblFileInfo;

    public FileClient() {
        setTitle("File Transfer Client - UDP");
        setSize(480, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitle = new JLabel("CLIENT - GỬI FILE QUA UDP", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0, 100, 0));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        add(lblTitle, BorderLayout.NORTH);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(txtLog);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Nhật Ký"));
        add(scrollPane, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout(5, 8));
        southPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 12, 10));

        lblFileInfo = new JLabel("  Chưa chọn file", SwingConstants.LEFT);
        lblFileInfo.setForeground(Color.GRAY);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("Chưa gửi");

        JButton btnChoose = new JButton("Chọn File & Gửi");
        btnChoose.setBackground(new Color(0, 100, 0));
        btnChoose.setForeground(Color.BLACK);
        btnChoose.addActionListener(e -> sendFile());

        southPanel.add(lblFileInfo, BorderLayout.NORTH);
        southPanel.add(progressBar, BorderLayout.CENTER);
        southPanel.add(btnChoose, BorderLayout.SOUTH);
        add(southPanel, BorderLayout.SOUTH);

        setVisible(true);
        log("Client sẵn sàng. Nhấn 'Chọn File & Gửi' để bắt đầu.");
    }

    private void sendFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (file == null || !file.exists()) return;

        lblFileInfo.setText("  " + file.getName() + "  (" + formatSize(file.length()) + ")");
        new Thread(() -> doSendFile(file)).start();
    }

    private void doSendFile(File file) {
        setProgress(0, "Đang kết nối...");
        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress serverAddr = InetAddress.getByName("localhost");
            int port = 6005;

            // 1. Gửi HEADER
            String header = "HEADER|" + file.getName() + "|" + file.length();
            byte[] headerData = header.getBytes("UTF-8");
            socket.send(new DatagramPacket(headerData, headerData.length, serverAddr, port));

            // Chờ OK từ Server để tiếp tục (timeout 3 giây)
            socket.setSoTimeout(3000);
            byte[] ackBuf = new byte[256];
            DatagramPacket ackPkt = new DatagramPacket(ackBuf, ackBuf.length);
            try {
                socket.receive(ackPkt);
                String ack = new String(ackPkt.getData(), 0, ackPkt.getLength());
                if (!"OK".equals(ack)) throw new Exception("Server trả lời không đúng.");
            } catch (SocketTimeoutException ex) {
                log("Không nhận được phản hồi từ Server. Hãy kiểm tra Server UDP.");
                setProgress(0, "Lỗi kết nối!");
                return;
            }

            log("Bắt đầu gửi file...");
            // 2. Gửi dữ liệu theo chunk
            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[50000]; // 50KB mỗi gói
            int read;
            long totalSent = 0;
            long fileSize = file.length();

            while ((read = fis.read(buffer)) != -1) {
                DatagramPacket packet = new DatagramPacket(buffer, read, serverAddr, port);
                socket.send(packet);
                totalSent += read;
                int percent = (fileSize > 0) ? (int) (totalSent * 100 / fileSize) : 100;
                setProgress(percent, "Đang gửi... " + percent + "%");
                
                // Sleep nhỏ để UDP không bị rớt gói quá nhiều
                Thread.sleep(5);
            }
            fis.close();

            // 3. Gửi END
            byte[] endData = "END".getBytes("UTF-8");
            socket.send(new DatagramPacket(endData, endData.length, serverAddr, port));

            setProgress(100, "Gửi hoàn tất!");
            log("Gửi file thành công!\n");

        } catch (Exception e) {
            log("Lỗi: " + e.getMessage());
            setProgress(0, "Lỗi!");
        }
    }

    private void setProgress(int value, String text) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(value);
            progressBar.setString(text);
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
