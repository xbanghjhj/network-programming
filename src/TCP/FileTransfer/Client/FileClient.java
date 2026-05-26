package TCP.FileTransfer.Client;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class FileClient extends JFrame {
    private final JTextArea txtLog;
    private final JProgressBar progressBar;
    private final JLabel lblFileInfo;

    public FileClient() {
        setTitle("File Transfer Client - TCP");
        setSize(480, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JLabel lblTitle = new JLabel("CLIENT - GỬI FILE QUA TCP", SwingConstants.CENTER);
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
        try (Socket socket = new Socket("localhost", 6006);
             DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
             DataInputStream dis = new DataInputStream(socket.getInputStream())) {
             
            // Gửi HEADER
            dos.writeUTF(file.getName());
            dos.writeLong(file.length());
            
            // Chờ OK
            String ack = dis.readUTF();
            if (!"OK".equals(ack)) {
                throw new Exception("Server từ chối nhận file.");
            }
            
            log("Bắt đầu gửi file...");
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int read;
                long totalSent = 0;
                long fileSize = file.length();
                while ((read = fis.read(buffer)) != -1) {
                    dos.write(buffer, 0, read);
                    totalSent += read;
                    int percent = (fileSize > 0) ? (int) (totalSent * 100 / fileSize) : 100;
                    setProgress(percent, "Đang gửi... " + percent + "%");
                }
            }
            
            // Chờ xác nhận đã nhận xong
            String done = dis.readUTF();
            if ("DONE".equals(done)) {
                setProgress(100, "Gửi hoàn tất!");
                log("Gửi file thành công!\n");
            } else {
                throw new Exception("Lỗi khi kết thúc truyền file.");
            }
             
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
