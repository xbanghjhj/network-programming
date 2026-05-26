package TCP.ChatTCP.Server;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

/**
 * TCP Chat Server (Port 2026)
 * Hỗ trợ: Đăng nhập, chat ALL, chat phòng, tin nhắn riêng (PM), gửi file.
 */
public class ChatServer extends JFrame {

    private static final int PORT = 2026;

    private final JTextArea txtLog;
    private final JLabel lblStatus;
    private ServerSocket serverSocket;

    // username → handler
    private final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();
    // roomName → set of usernames
    private final Map<String, Set<String>> rooms = new ConcurrentHashMap<>();

    private DefaultListModel<String> userListModel;
    private JList<String> userList;
    private DefaultListModel<String> roomListModel;
    private JList<String> roomList;

    private JButton createStyledButton(String text, Color bgNormal, Color bgHover) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.BLACK); // Text is black
        btn.setBackground(bgNormal);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgNormal.darker(), 1),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(bgHover);
                    btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(bgHover.darker(), 1),
                        BorderFactory.createEmptyBorder(6, 12, 6, 12)
                    ));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgNormal);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(bgNormal.darker(), 1),
                    BorderFactory.createEmptyBorder(6, 12, 6, 12)
                ));
            }
        });
        return btn;
    }

    public ChatServer() {
        setTitle("TCP Chat Server (Port " + PORT + ")");
        setSize(650, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // Header Panel - Modern style
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(79, 70, 229)); // Indigo accent
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        
        JLabel lblTitle = new JLabel("CHAT SERVER TCP", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        
        JLabel lblSub = new JLabel("Dashboard điều khiển hệ thống", SwingConstants.RIGHT);
        lblSub.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblSub.setForeground(new Color(224, 231, 255));
        headerPanel.add(lblSub, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);

        // Split pane chung cho Log và Danh sách
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.65);
        splitPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        splitPane.setDividerSize(6);

        // Log area
        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtLog.setBackground(new Color(15, 23, 42)); // Slate 900
        txtLog.setForeground(new Color(241, 245, 249)); // Slate 100
        txtLog.setCaretColor(Color.WHITE);
        txtLog.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        
        JScrollPane scroll = new JScrollPane(txtLog);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            "Nhật Ký Hoạt Động Server",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            new Color(79, 70, 229)
        ));
        splitPane.setLeftComponent(scroll);

        // Right panel cho user và room
        JPanel listPanel = new JPanel(new GridLayout(2, 1, 0, 5));

        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        userList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userList.setBackground(new Color(248, 250, 252));
        userList.setSelectionBackground(new Color(224, 242, 254));
        userList.setSelectionForeground(Color.BLACK);
        userList.setFixedCellHeight(26);
        
        JScrollPane userScroll = new JScrollPane(userList);
        userScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            "User online",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            new Color(79, 70, 229)
        ));

        roomListModel = new DefaultListModel<>();
        roomList = new JList<>(roomListModel);
        roomList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roomList.setBackground(new Color(248, 250, 252));
        roomList.setSelectionBackground(new Color(224, 242, 254));
        roomList.setSelectionForeground(Color.BLACK);
        roomList.setFixedCellHeight(26);
        
        JScrollPane roomScroll = new JScrollPane(roomList);
        roomScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            "Phòng đang hoạt động",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            new Color(79, 70, 229)
        ));

        listPanel.add(userScroll);
        listPanel.add(roomScroll);

        splitPane.setRightComponent(listPanel);
        add(splitPane, BorderLayout.CENTER);

        // Bottom
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 0));
        bottomPanel.setBackground(new Color(248, 250, 252));
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        lblStatus = new JLabel("● Chưa khởi động...");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(Color.GRAY);

        JButton btnStart = createStyledButton("Khởi Động Server", new Color(16, 185, 129), new Color(5, 150, 105)); // Green palette, text color black
        btnStart.addActionListener(e -> {
            btnStart.setEnabled(false);
            startServer();
        });

        bottomPanel.add(lblStatus, BorderLayout.CENTER);
        bottomPanel.add(btnStart, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Tạo phòng mặc định
        rooms.put("room1", ConcurrentHashMap.newKeySet());
        updateDashboard();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                stopServer();
            }
        });
    }

    // ============================= SERVER LOGIC =============================

    private void startServer() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket();
                serverSocket.setReuseAddress(true);
                serverSocket.bind(new InetSocketAddress(PORT));
                setStatus("Đang chạy tại cổng " + PORT, new Color(16, 185, 129));
                log("Server khởi động, đang chờ kết nối...");

                while (!serverSocket.isClosed()) {
                    Socket sock = serverSocket.accept();
                    new Thread(new ClientHandler(sock)).start();
                    log("Client kết nối: " + sock.getInetAddress().getHostAddress());
                }
            } catch (IOException e) {
                if (serverSocket != null && !serverSocket.isClosed())
                    log("Lỗi Server: " + e.getMessage());
            }
        }).start();
    }

    private void stopServer() {
        try {
            if (serverSocket != null)
                serverSocket.close();
        } catch (IOException ignored) {
        }
    }

    /** Gửi tin nhắn đến tất cả client (có thể loại trừ 1 người)
     * @param message
     * @param excludeUser */
    public void broadcast(String message, String excludeUser) {
        for (Map.Entry<String, ClientHandler> e : clients.entrySet()) {
            if (!e.getKey().equals(excludeUser))
                e.getValue().send(message);
        }
    }

    /** Gửi đến tất cả thành viên trong phòng
     * @param room
     * @param message
     * @param excludeUser */
    public void sendToRoom(String room, String message, String excludeUser) {
        Set<String> members = rooms.get(room);
        if (members == null)
            return;
        for (String u : members) {
            if (!u.equals(excludeUser)) {
                ClientHandler h = clients.get(u);
                if (h != null)
                    h.send(message);
            }
        }
    }

    /** Gửi danh sách người dùng đến tất cả */
    public void broadcastUserList() {
        String list = String.join(",", clients.keySet());
        String msg = "USERLIST " + list;
        for (ClientHandler h : clients.values())
            h.send(msg);
    }

    private void setStatus(String msg, Color color) {
        SwingUtilities.invokeLater(() -> {
            lblStatus.setText("  " + msg);
            lblStatus.setForeground(color);
        });
    }

    public void log(String msg) {
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
        SwingUtilities.invokeLater(() -> {
            txtLog.append("[" + time + "] " + msg + "\n");
            txtLog.setCaretPosition(txtLog.getDocument().getLength());
        });
    }

    public void updateDashboard() {
        SwingUtilities.invokeLater(() -> {
            userListModel.clear();
            for (String u : clients.keySet()) {
                userListModel.addElement(u);
            }

            roomListModel.clear();
            for (String r : rooms.keySet()) {
                roomListModel.addElement(r + " (" + rooms.get(r).size() + " user(s))");
            }
        });
    }

    // ============================= CLIENT HANDLER =============================

    private class ClientHandler implements Runnable {
        private final Socket socket;
        private DataInputStream dis;
        private DataOutputStream dos;
        private String username = null;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                dis = new DataInputStream(socket.getInputStream());
                dos = new DataOutputStream(socket.getOutputStream());
                send("SYS Welcome! Use LOGIN");

                String line;
                while ((line = dis.readUTF()) != null) {
                    handleMessage(line);
                }
            } catch (IOException ignored) {
            } finally {
                cleanup();
            }
        }

        private void handleMessage(String raw) {
            // Phân tích lệnh: CMD arg1 content...
            String[] parts = raw.split(" ", 3);
            String cmd = parts[0].toUpperCase();

            switch (cmd) {
                case "LOGIN" -> {
                    if (parts.length >= 2) {
                        username = parts[1].trim();
                        clients.put(username, this);
                        send("SYS Login success as: " + username);
                        broadcast("SYS [System] " + username + " joined.", username);
                        broadcastUserList();
                        log(username + " đã đăng nhập.");

                        // Tự động join vào room1
                        rooms.computeIfAbsent("room1", k -> ConcurrentHashMap.newKeySet()).add(username);
                        send("SYS [Server] Hello form Server");
                        send("SYS Tự động join vào room1");
                        ChatServer.this.updateDashboard();
                    }
                }

                case "MSG" -> {
                    if (username == null || parts.length < 3)
                        break;
                    String target = parts[1];
                    String content = parts[2];
                    if ("ALL".equalsIgnoreCase(target)) {
                        broadcast("CHAT ALL " + username + " " + content, username);
                    } else {
                        Set<String> members = rooms.get(target);
                        if (members != null && members.contains(username)) {
                            sendToRoom(target, "CHAT " + target + " " + username + " " + content, username);
                        } else {
                            send("SYS [Error] Bạn không ở trong phòng này: " + target);
                        }
                    }
                    log("[" + target + "] " + username + ": " + content);
                }

                case "PM" -> {
                    if (username == null || parts.length < 3)
                        break;
                    String pmTarget = parts[1];
                    String pmContent = parts[2];
                    ClientHandler pmHandler = clients.get(pmTarget);
                    if (pmHandler != null) {
                        pmHandler.send("PM " + username + " " + pmContent);
                        log("[PM] " + username + " → " + pmTarget + ": " + pmContent);
                    }
                }

                case "CREATE" -> {
                    if (username == null || parts.length < 2)
                        break;
                    String newRoom = parts[1];
                    rooms.computeIfAbsent(newRoom, k -> ConcurrentHashMap.newKeySet()).add(username);
                    send("SYS Room '" + newRoom + "' created and joined.");
                    broadcast("SYS [System] Room '" + newRoom + "' created by " + username, username);
                    log(username + " tạo phòng: " + newRoom);
                    ChatServer.this.updateDashboard();
                }

                case "JOIN" -> {
                    if (username == null || parts.length < 2)
                        break;
                    String joinRoom = parts[1];
                    rooms.computeIfAbsent(joinRoom, k -> ConcurrentHashMap.newKeySet()).add(username);
                    send("SYS Joined room: " + joinRoom);
                    sendToRoom(joinRoom, "SYS [System] " + username + " joined room: " + joinRoom, username);
                    log(username + " vào phòng: " + joinRoom);
                    ChatServer.this.updateDashboard();
                }

                case "LEAVE" -> {
                    if (username == null || parts.length < 2)
                        break;
                    String leaveRoom = parts[1];
                    Set<String> lr = rooms.get(leaveRoom);
                    if (lr != null)
                        lr.remove(username);
                    send("SYS Left room: " + leaveRoom);
                    sendToRoom(leaveRoom, "SYS [System] " + username + " left room: " + leaveRoom, username);
                    log(username + " rời phòng: " + leaveRoom);
                    ChatServer.this.updateDashboard();
                }

                case "FILE" -> {
                    // FILE targetUser filename|base64data
                    if (username == null || parts.length < 3)
                        break;
                    String fileTarget = parts[1];
                    String fileData = parts[2];
                    if ("ALL".equalsIgnoreCase(fileTarget)) {
                        broadcast("FILE " + username + " " + fileData, username);
                    } else if (fileTarget.toLowerCase().contains("room") || rooms.containsKey(fileTarget)) {
                        Set<String> members = rooms.get(fileTarget);
                        if (members != null && members.contains(username)) {
                            sendToRoom(fileTarget, "FILE " + username + " " + fileData, username);
                        } else {
                            send("SYS [Error] Bạn không ở trong phòng này: " + fileTarget);
                        }
                    } else {
                        ClientHandler fh = clients.get(fileTarget);
                        if (fh != null)
                            fh.send("FILE " + username + " " + fileData);
                    }
                    log(username + " gửi file tới " + fileTarget);
                }

                default -> log("Unknown cmd from " + username + ": " + raw);
            }
        }

        public synchronized void send(String msg) {
            try {
                dos.writeUTF(msg);
                dos.flush();
            } catch (IOException ignored) {
            }
        }

        private void cleanup() {
            if (username != null) {
                clients.remove(username);
                for (Set<String> r : rooms.values())
                    r.remove(username);
                broadcast("SYS [System] " + username + " disconnected.", username);
                broadcastUserList();
                log(username + " ngắt kết nối.");
                ChatServer.this.updateDashboard();
            }
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }
}