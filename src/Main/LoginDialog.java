package Main;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Hộp thoại đăng nhập bảo mật cho ứng dụng Lập Trình Mạng.
 * Username: nguyenxuanbang | Password: 52300177
 */
public class LoginDialog extends JDialog {

    // Thông tin đăng nhập hợp lệ
    private static final String VALID_USERNAME = "nguyenxuanbang";
    private static final String VALID_PASSWORD = "52300177";

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnExit;
    private JLabel lblStatus;
    private boolean loginSuccess = false;

    // Màu sắc chủ đề
    private static final Color COLOR_BG        = new Color(15, 23, 42);
    private static final Color COLOR_CARD      = new Color(30, 41, 59);
    private static final Color COLOR_ACCENT    = new Color(59, 130, 246);
    private static final Color COLOR_ACCENT2   = new Color(99, 102, 241);
    private static final Color COLOR_TEXT      = new Color(226, 232, 240);
    private static final Color COLOR_SUBTEXT   = new Color(148, 163, 184);
    private static final Color COLOR_BORDER    = new Color(51, 65, 85);
    private static final Color COLOR_ERROR     = new Color(239, 68, 68);
    private static final Color COLOR_SUCCESS   = new Color(34, 197, 94);
    private static final Color COLOR_FIELD_BG  = new Color(15, 23, 42);

    public LoginDialog(Frame owner) {
        super(owner, "Đăng Nhập Hệ Thống", true);
        initUI();
    }

    private void initUI() {
        setSize(460, 560);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        // Xử lý sự kiện đóng cửa sổ
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApp();
            }
        });

        // Panel nền chính (gradient background)
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(15, 23, 42),
                        getWidth(), getHeight(), new Color(30, 27, 75)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        setContentPane(mainPanel);

        // Card trung tâm
        JPanel cardPanel = createCardPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        mainPanel.add(cardPanel, gbc);
    }

    private JPanel createCardPanel() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(COLOR_CARD);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2d.setColor(COLOR_BORDER);
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(380, 460));
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 30, 0, 30);

        // === ICON KHÓA ===
        JLabel lblIcon = new JLabel("🔐", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        gbc.gridy = 0;
        gbc.insets = new Insets(30, 30, 5, 30);
        card.add(lblIcon, gbc);

        // === TIÊU ĐỀ ===
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Times New Roman", Font.BOLD, 18));
        lblTitle.setForeground(COLOR_TEXT);
        gbc.gridy = 1;
        gbc.insets = new Insets(5, 30, 2, 30);
        card.add(lblTitle, gbc);

        // === PHỤ ĐỀ ===
        JLabel lblSubtitle = new JLabel("Ứng Dụng Lập Trình Mạng TCP/UDP", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Times New Roman", Font.ITALIC, 13));
        lblSubtitle.setForeground(COLOR_SUBTEXT);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 30, 20, 30);
        card.add(lblSubtitle, gbc);

        // === ĐƯỜNG KẺ PHÂN CÁCH ===
        JSeparator sep = new JSeparator();
        sep.setForeground(COLOR_BORDER);
        sep.setBackground(COLOR_BORDER);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 20, 20, 20);
        card.add(sep, gbc);

        // === LABEL USERNAME ===
        JLabel lblUser = new JLabel("  Tên đăng nhập");
        lblUser.setFont(new Font("Times New Roman", Font.BOLD, 13));
        lblUser.setForeground(COLOR_SUBTEXT);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 30, 4, 30);
        card.add(lblUser, gbc);

        // === FIELD USERNAME ===
        txtUsername = createStyledTextField("Nhập tên đăng nhập...");
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 30, 15, 30);
        card.add(txtUsername, gbc);

        // === LABEL PASSWORD ===
        JLabel lblPass = new JLabel("  Mật khẩu");
        lblPass.setFont(new Font("Times New Roman", Font.BOLD, 13));
        lblPass.setForeground(COLOR_SUBTEXT);
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 30, 4, 30);
        card.add(lblPass, gbc);

        // === FIELD PASSWORD ===
        txtPassword = createStyledPasswordField("Nhập mật khẩu...");
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 30, 8, 30);
        card.add(txtPassword, gbc);

        // === LABEL TRẠNG THÁI ===
        lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Times New Roman", Font.BOLD, 12));
        lblStatus.setForeground(COLOR_ERROR);
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 30, 10, 30);
        card.add(lblStatus, gbc);

        // === NÚT ĐĂNG NHẬP ===
        btnLogin = createGradientButton("Đăng Nhập", true);
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 30, 10, 30);
        card.add(btnLogin, gbc);

        // === NÚT THOÁT ===
        btnExit = createGradientButton("Thoát", false);
        gbc.gridy = 10;
        gbc.insets = new Insets(0, 30, 30, 30);
        card.add(btnExit, gbc);

        // === GẮN SỰ KIỆN ===
        btnLogin.addActionListener(e -> doLogin());
        btnExit.addActionListener(e -> exitApp());

        // Nhấn Enter để đăng nhập
        txtUsername.addActionListener(e -> txtPassword.requestFocus());
        txtPassword.addActionListener(e -> doLogin());

        return card;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(COLOR_FIELD_BG);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2d.setColor(isFocusOwner() ? COLOR_ACCENT : COLOR_BORDER);
                g2d.setStroke(new BasicStroke(isFocusOwner() ? 2f : 1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        field.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        field.setForeground(COLOR_TEXT);
        field.setCaretColor(COLOR_ACCENT);
        field.setPreferredSize(new Dimension(0, 40));

        // Placeholder text
        field.setText(placeholder);
        field.setForeground(COLOR_SUBTEXT);
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(COLOR_TEXT);
                }
                field.repaint();
            }
            @Override public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(COLOR_SUBTEXT);
                }
                field.repaint();
            }
        });

        return field;
    }

    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(COLOR_FIELD_BG);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2d.setColor(isFocusOwner() ? COLOR_ACCENT : COLOR_BORDER);
                g2d.setStroke(new BasicStroke(isFocusOwner() ? 2f : 1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        field.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        field.setForeground(COLOR_SUBTEXT);
        field.setCaretColor(COLOR_ACCENT);
        field.setPreferredSize(new Dimension(0, 40));
        field.setEchoChar((char) 0); // Hiển thị placeholder text

        // Placeholder
        field.setText(placeholder);
        field.addFocusListener(new FocusAdapter() {
            boolean showingPlaceholder = true;

            @Override public void focusGained(FocusEvent e) {
                if (showingPlaceholder) {
                    field.setText("");
                    field.setEchoChar('●');
                    field.setForeground(COLOR_TEXT);
                    showingPlaceholder = false;
                }
                field.repaint();
            }
            @Override public void focusLost(FocusEvent e) {
                if (field.getPassword().length == 0) {
                    field.setEchoChar((char) 0);
                    field.setText(placeholder);
                    field.setForeground(COLOR_SUBTEXT);
                    showingPlaceholder = true;
                }
                field.repaint();
            }
        });

        return field;
    }

    private JButton createGradientButton(String text, boolean isPrimary) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (isPrimary) {
                    Color c1 = hovered ? new Color(37, 99, 235) : COLOR_ACCENT;
                    Color c2 = hovered ? new Color(67, 56, 202) : COLOR_ACCENT2;
                    GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), 0, c2);
                    g2d.setPaint(gp);
                } else {
                    g2d.setColor(hovered ? new Color(51, 65, 85) : new Color(30, 41, 59));
                }

                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                if (!isPrimary) {
                    g2d.setColor(COLOR_BORDER);
                    g2d.setStroke(new BasicStroke(1.5f));
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }

                g2d.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("Times New Roman", Font.BOLD, 14));
        btn.setForeground(isPrimary ? Color.BLACK : COLOR_SUBTEXT);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 42));

        return btn;
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        char[] passwordChars = txtPassword.getPassword();
        String password = new String(passwordChars).trim();

        // Kiểm tra placeholder
        if (username.equals("Nhập tên đăng nhập...")) username = "";
        if (password.equals("Nhập mật khẩu..."))     password = "";

        if (username.isEmpty() || password.isEmpty()) {
            showStatus("Vui lòng nhập đầy đủ thông tin!", COLOR_ERROR);
            shakeDialog();
            return;
        }

        if (VALID_USERNAME.equals(username) && VALID_PASSWORD.equals(password)) {
            showStatus("Đăng nhập thành công!", COLOR_SUCCESS);
            loginSuccess = true;

            // Delay nhỏ để thấy thông báo thành công rồi đóng
            Timer timer = new Timer(800, e -> dispose());
            timer.setRepeats(false);
            timer.start();
        } else {
            showStatus("Sai tên đăng nhập hoặc mật khẩu!", COLOR_ERROR);
            txtPassword.setText("");
            shakeDialog();
        }
    }

    private void showStatus(String message, Color color) {
        lblStatus.setText(message);
        lblStatus.setForeground(color);
    }

    /** Hiệu ứng rung khi đăng nhập sai */
    private void shakeDialog() {
        Point originalLocation = getLocation();
        Timer timer = new Timer(30, null);
        final int[] count = {0};
        final int[] direction = {1};
        timer.addActionListener(e -> {
            if (count[0] >= 10) {
                timer.stop();
                setLocation(originalLocation);
            } else {
                setLocation(originalLocation.x + direction[0] * 8, originalLocation.y);
                direction[0] = -direction[0];
                count[0]++;
            }
        });
        timer.start();
    }

    private void exitApp() {
        int option = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn thoát ứng dụng không?",
                "Xác nhận thoát",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (option == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /** @return true nếu đăng nhập thành công */
    public boolean isLoginSuccess() {
        return loginSuccess;
    }
}
