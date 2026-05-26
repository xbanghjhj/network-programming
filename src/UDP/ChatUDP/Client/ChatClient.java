package UDP.ChatUDP.Client;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.Base64;

/**
 * Cổng mặc định: 6004
 * Chức năng: Login, Broadcast (ALL), Chat Phòng, PM (double-click),
 * Emoji, Gửi File (File nhỏ qua DatagramPacket), Set Avatar.
 */
public class ChatClient extends JFrame {

    // ===== Kết nối =====
    private JTextField txtServer, txtPort, txtUsername;
    private JButton btnStart, btnLogin;

    // ===== Chat area + tabs =====
    private JTextArea txtChat;
    private JTabbedPane tabs;

    // ===== Danh sách user =====
    private DefaultListModel<String> userListModel;
    private JList<String> userList;

    // ===== Phòng =====
    private JCheckBox chkBroadcast;
    private JComboBox<String> cmbRooms;
    private JTextField txtNewRoom;
    private JButton btnCreate, btnJoin, btnLeave;

    // ===== Nhắn tin =====
    private JTextField txtMessage;
    private JButton btnSend, btnSendFile;

    // ===== Network (UDP) =====
    private DatagramSocket socket;
    private InetAddress serverAddress;
    private int serverPortNum;
    private volatile boolean connected = false;
    private volatile boolean loggedIn = false;

    // ===== Emoji =====
    private static final String[] EMOJIS = { "😀", "😂", "❤️", "👍", "🙏", "🔥", "📝" };

    // ===== Colors =====
    private final Color colCyanLight = new Color(102, 255, 204); // #66FFCC
    private final Color colCyanBright = new Color(51, 255, 255); // #33FFFF
    private final Color colPink = new Color(255, 204, 204); // #FFCCCC
    private final Color colPurple = new Color(204, 153, 204); // #CC99CC

    // ============================= CONSTRUCTOR =============================
    public ChatClient() {
        setTitle("ChatClientUDP");
        setSize(710, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        buildUI();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disconnect();
            }
        });
    }

    // ============================= BUILD UI =============================
    private void buildUI() {
        setLayout(new BorderLayout(5, 5));

        // ---- NORTH: thanh kết nối ----
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        topBar.setBackground(new Color(248, 250, 252));
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));

        topBar.add(bold("Server:"));
        txtServer = new JTextField("localhost", 9);
        styleTextField(txtServer);
        topBar.add(txtServer);

        topBar.add(bold("Port:"));
        txtPort = new JTextField("6004", 5);
        styleTextField(txtPort);
        topBar.add(txtPort);

        topBar.add(bold("Username:"));
        txtUsername = new JTextField("user1", 7);
        styleTextField(txtUsername);
        topBar.add(txtUsername);

        btnStart = makeBtn("Start", colCyanLight, Color.BLACK);
        btnLogin = makeBtn("Login", colCyanBright, Color.BLACK);
        btnLogin.setEnabled(false);

        btnStart.addActionListener(e -> toggleConnect());
        btnLogin.addActionListener(e -> login());

        topBar.add(btnStart);
        topBar.add(btnLogin);
        add(topBar, BorderLayout.NORTH);

        // ---- CENTER: tabs + user panel ----
        JPanel centerPanel = new JPanel(new BorderLayout(6, 0));
        centerPanel.setBorder(new EmptyBorder(5, 8, 2, 8));
        centerPanel.setBackground(Color.WHITE);

        // Tabs
        tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        txtChat = new JTextArea();
        txtChat.setEditable(false);
        txtChat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtChat.setLineWrap(true);
        txtChat.setWrapStyleWord(true);
        txtChat.setBackground(Color.WHITE);
        txtChat.setForeground(new Color(15, 23, 42)); // Slate 900
        txtChat.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        
        JScrollPane chatScroll = new JScrollPane(txtChat);
        chatScroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        tabs.addTab("ALL", chatScroll);
        centerPanel.add(tabs, BorderLayout.CENTER);

        // User list
        JPanel usersPanel = new JPanel(new BorderLayout());
        usersPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            "Users online (double-click PM)",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 11),
            new Color(79, 70, 229)
        ));
        usersPanel.setPreferredSize(new Dimension(180, 0));
        usersPanel.setBackground(Color.WHITE);
        
        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        userList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userList.setBackground(new Color(248, 250, 252));
        userList.setSelectionBackground(new Color(224, 242, 254));
        userList.setSelectionForeground(Color.BLACK);
        userList.setFixedCellHeight(26);
        userList.setCellRenderer(new UserCellRenderer());
        userList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    String sel = userList.getSelectedValue();
                    if (sel != null)
                        openPMDialog(stripDot(sel));
                }
            }
        });
        JScrollPane userScroll = new JScrollPane(userList);
        userScroll.setBorder(BorderFactory.createEmptyBorder());
        usersPanel.add(userScroll);
        centerPanel.add(usersPanel, BorderLayout.EAST);

        add(centerPanel, BorderLayout.CENTER);

        // ---- SOUTH: rooms + emoji + input ----
        JPanel south = new JPanel(new BorderLayout(0, 4));
        south.setBackground(new Color(248, 250, 252));
        south.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        // Row 1: Phòng
        JPanel roomRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        roomRow.setBackground(new Color(248, 250, 252));
        
        chkBroadcast = new JCheckBox("Broadcast (ALL)", true);
        chkBroadcast.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkBroadcast.setBackground(new Color(248, 250, 252));
        chkBroadcast.setFocusPainted(false);

        cmbRooms = new JComboBox<>(new String[] { "room1" });
        cmbRooms.setPreferredSize(new Dimension(100, 26));
        cmbRooms.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbRooms.setBackground(Color.WHITE);

        txtNewRoom = new JTextField("room1", 7);
        styleTextField(txtNewRoom);
        
        btnCreate = smallBtn("Create", colCyanBright);
        btnJoin = smallBtn("Join", colCyanLight);
        btnLeave = smallBtn("Leave", colPink);

        btnCreate.addActionListener(e -> createRoom());
        btnJoin.addActionListener(e -> joinRoom());
        btnLeave.addActionListener(e -> leaveRoom());

        roomRow.add(chkBroadcast);
        roomRow.add(bold("Rooms:"));
        roomRow.add(cmbRooms);
        roomRow.add(txtNewRoom);
        roomRow.add(btnCreate);
        roomRow.add(btnJoin);
        roomRow.add(btnLeave);
        south.add(roomRow, BorderLayout.NORTH);

        // Row 2: Emoji
        JPanel emojiRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 1));
        emojiRow.setBackground(new Color(248, 250, 252));
        for (String emoji : EMOJIS) {
            JButton eb = new JButton(emoji);
            eb.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
            eb.setPreferredSize(new Dimension(36, 28));
            eb.setMargin(new Insets(0, 0, 0, 0));
            eb.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
            eb.setBackground(Color.WHITE);
            eb.setContentAreaFilled(false);
            eb.setOpaque(true);
            eb.setFocusPainted(false);
            eb.setCursor(new Cursor(Cursor.HAND_CURSOR));
            eb.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    eb.setBackground(new Color(241, 245, 249));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    eb.setBackground(Color.WHITE);
                }
            });
            eb.addActionListener(e -> txtMessage.setText(txtMessage.getText() + emoji));
            emojiRow.add(eb);
        }
        south.add(emojiRow, BorderLayout.CENTER);

        // Row 3: Input + Send
        JPanel msgRow = new JPanel(new BorderLayout(6, 0));
        msgRow.setBackground(new Color(248, 250, 252));
        
        txtMessage = new JTextField();
        styleTextField(txtMessage);
        txtMessage.addActionListener(e -> sendMessage());

        btnSend = makeBtn("Send", colCyanLight, Color.BLACK);
        btnSendFile = makeBtn("Send File", colPink, Color.BLACK);
        btnSend.setPreferredSize(new Dimension(85, 32));
        btnSendFile.setPreferredSize(new Dimension(100, 32));
        btnSend.addActionListener(e -> sendMessage());
        btnSendFile.addActionListener(e -> sendFile());

        JPanel sendBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        sendBtns.setBackground(new Color(248, 250, 252));
        sendBtns.add(btnSend);
        sendBtns.add(btnSendFile);

        msgRow.add(txtMessage, BorderLayout.CENTER);
        msgRow.add(sendBtns, BorderLayout.EAST);
        south.add(msgRow, BorderLayout.SOUTH);

        add(south, BorderLayout.SOUTH);
    }

    // ============================= CONNECT =============================
    private void toggleConnect() {
        if (connected) {
            disconnect();
            return;
        }

        String server = txtServer.getText().trim();
        int port;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException e) {
            showSys("Port không hợp lệ!");
            return;
        }

        try {
            serverAddress = InetAddress.getByName(server);
            serverPortNum = port;
            socket = new DatagramSocket(); // Mở cổng ngẫu nhiên ở client
            connected = true;

            btnStart.setText("Disconnect");
            btnStart.setBackground(colPink);
            btnLogin.setEnabled(true);
            showSys("UDP Socket Ready. Hãy nhấn Login để đăng nhập.");

            startReadThread();

        } catch (SocketException | UnknownHostException ex) {
            showSys("Không thể mở socket UDP: " + ex.getMessage());
        }
    }

    private void disconnect() {
        if (connected && loggedIn) {
            sendCmd("QUIT"); // Báo server xóa khỏi DS
        }
        connected = false;
        loggedIn = false;
        try {
            if (socket != null && !socket.isClosed())
                socket.close();
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            btnStart.setText("Start");
            btnStart.setBackground(colCyanLight);
            btnLogin.setEnabled(false);
        });
    }

    // ============================= READ THREAD =============================
    private void startReadThread() {
        new Thread(() -> {
            byte[] buf = new byte[65500]; // Tối đa UDP Datagram size
            try {
                while (connected) {
                    DatagramPacket packet = new DatagramPacket(buf, buf.length);
                    socket.receive(packet);
                    String msg = new String(packet.getData(), 0, packet.getLength(), "UTF-8");
                    processServerMessage(msg);
                }
            } catch (IOException e) {
                if (connected)
                    showSys("Đã dừng luồng nhận UDP.");
            }
        }).start();
    }

    private void processServerMessage(String raw) {
        if (raw.isEmpty())
            return;
        String[] parts = raw.split(" ", 3);
        String cmd = parts[0];

        switch (cmd) {
            case "SYS" -> showSys(parts.length > 1 ? raw.substring(4) : "");

            case "CHAT" -> {
                // CHAT <room> <username> <message>
                if (parts.length >= 3) {
                    String[] rest = parts[2].split(" ", 2);
                    String sender = rest[0];
                    String content = rest.length > 1 ? rest[1] : "";
                    showChat("[" + parts[1] + "] " + sender + ": " + content);
                }
            }

            case "PM" -> {
                // PM <sender> <message>
                if (parts.length >= 3)
                    showChat("[ PM ] " + parts[1] + ": " + parts[2]);
            }

            case "USERLIST" -> {
                // USERLIST user1,user2,...
                if (parts.length >= 2) {
                    String[] users = parts[1].split(",");
                    SwingUtilities.invokeLater(() -> {
                        userListModel.clear();
                        for (String u : users)
                            if (!u.isEmpty())
                                userListModel.addElement("● " + u);
                    });
                }
            }

            case "FILE" -> {
                // FILE <sender> <filename|base64>
                if (parts.length >= 3)
                    receiveFile(parts[1], parts[2]);
            }
        }
    }

    // ============================= ACTIONS =============================
    private void login() {
        if (!connected)
            return;
        String uname = txtUsername.getText().trim();
        if (uname.isEmpty())
            return;
        sendCmd("LOGIN " + uname);
        loggedIn = true;
        btnLogin.setEnabled(false);
    }

    private void sendMessage() {
        if (!connected || !loggedIn) {
            showSys("Hãy kết nối và đăng nhập trước!");
            return;
        }
        String msg = txtMessage.getText().trim();
        if (msg.isEmpty())
            return;

        String target = chkBroadcast.isSelected()
                ? "ALL"
                : (String) cmbRooms.getSelectedItem();
        if (target == null)
            target = "ALL";

        sendCmd("MSG " + target + " " + msg);
        showChat("[" + target + "] " + txtUsername.getText().trim() + ": " + msg);
        txtMessage.setText("");
    }

    private void sendFile() {
        if (!connected || !loggedIn)
            return;
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
            return;
        File file = chooser.getSelectedFile();

        // Vì UDP Datagram giới hạn kích thước gói nhỏ hơn 64KB, file nên nhỏ hơn khoản
        // ~45KB.
        if (file.length() > 40000) {
            JOptionPane.showMessageDialog(this, "Trong chế độ UDP này chỉ hỗ trợ gửi file nhỏ gọn dưới 40KB!",
                    "File quá lớn", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new Thread(() -> {
            try {
                byte[] data = java.nio.file.Files.readAllBytes(file.toPath());
                String encoded = Base64.getEncoder().encodeToString(data);
                sendCmd("FILE ALL " + file.getName() + "|" + encoded);
                showSys("Đã gửi file nhỏ (UDP Payload): " + file.getName());
            } catch (IOException ex) {
                showSys("Lỗi gửi file: " + ex.getMessage());
            }
        }).start();
    }

    private void receiveFile(String sender, String filePayload) {
        String[] dd = filePayload.split("\\|", 2);
        if (dd.length < 2)
            return;
        String fileName = dd[0];
        showSys("Đang nhận file '" + fileName + "' từ " + sender + "...");
        SwingUtilities.invokeLater(() -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File(fileName));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try (FileOutputStream fos = new FileOutputStream(chooser.getSelectedFile())) {
                    fos.write(Base64.getDecoder().decode(dd[1]));
                    showSys("Đã lưu file '" + fileName + "' từ " + sender);
                } catch (Exception ex) {
                    showSys("Lỗi lưu file: " + ex.getMessage());
                }
            }
        });
    }

    private void createRoom() {
        if (!connected || !loggedIn)
            return;
        String room = txtNewRoom.getText().trim();
        if (room.isEmpty())
            return;
        sendCmd("CREATE " + room);
        addRoomToCombo(room);
    }

    private void joinRoom() {
        if (!connected || !loggedIn)
            return;
        String room = txtNewRoom.getText().trim();
        if (room.isEmpty())
            return;
        sendCmd("JOIN " + room);
        addRoomToCombo(room);
    }

    private void leaveRoom() {
        if (!connected || !loggedIn)
            return;
        String room = (String) cmbRooms.getSelectedItem();
        if (room == null)
            return;
        sendCmd("LEAVE " + room);
        cmbRooms.removeItem(room);
    }

    private void addRoomToCombo(String room) {
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) cmbRooms.getModel();
        if (model.getIndexOf(room) < 0)
            cmbRooms.addItem(room);
        cmbRooms.setSelectedItem(room);
    }


    private void openPMDialog(String target) {
        String msg = JOptionPane.showInputDialog(this,
                "Nhắn tin riêng tới: " + target, "Private Message (UDP)", JOptionPane.PLAIN_MESSAGE);
        if (msg != null && !msg.isEmpty()) {
            sendCmd("PM " + target + " " + msg);
            showChat("[ PM → " + target + " ] " + txtUsername.getText().trim() + ": " + msg);
        }
    }

    // ============================= HELPERS =============================
    private void sendCmd(String cmd) {
        if (!connected || socket == null || serverAddress == null)
            return;
        try {
            byte[] data = cmd.getBytes("UTF-8");
            DatagramPacket pkt = new DatagramPacket(data, data.length, serverAddress, serverPortNum);
            socket.send(pkt);
        } catch (IOException ex) {
            showSys("Lỗi gửi lệnh UDP: " + ex.getMessage());
        }
    }

    private void showSys(String msg) {
        SwingUtilities.invokeLater(() -> {
            txtChat.append("[SYS] " + msg + "\n");
            txtChat.setCaretPosition(txtChat.getDocument().getLength());
        });
    }

    private void showChat(String msg) {
        SwingUtilities.invokeLater(() -> {
            txtChat.append(msg + "\n");
            txtChat.setCaretPosition(txtChat.getDocument().getLength());
        });
    }

    private String stripDot(String s) {
        return s.startsWith("● ") ? s.substring(2) : s;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.setBackground(Color.WHITE);
    }

    private JButton makeBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.BLACK); // Force black text
        btn.setBackground(bg);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bg.darker(), 1),
            BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(bg.brighter());
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    private JButton smallBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setForeground(Color.BLACK); // Force black text
        btn.setBackground(bg);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bg.darker(), 1),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(bg.brighter());
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    private JLabel bold(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(new Color(71, 85, 105)); // Slate 600
        return l;
    }

    // ============================= USER CELL RENDERER
    // =============================
    private static class UserCellRenderer extends DefaultListCellRenderer {
        private final Border paddingBorder = BorderFactory.createEmptyBorder(2, 6, 2, 6);

        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value, int index, boolean isSelected, boolean cellFocused) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellFocused);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            label.setBorder(paddingBorder);

            String valStr = String.valueOf(value);
            if (valStr.startsWith("● ")) {
                label.setText("<html><font color='#10B981'>● </font>" + valStr.substring(2) + "</html>");
            }

            if (isSelected) {
                label.setBackground(new Color(224, 242, 254)); // Slate light blue selection
                label.setForeground(Color.BLACK);
            } else {
                label.setBackground(new Color(248, 250, 252));
            }
            return label;
        }
    }
}
