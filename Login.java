import java.awt.*;
import java.awt.geom.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.*;
public class Login {

    // ── Design tokens ─────────────────────────────────────────────────────────
    static final Color BG         = new Color(18, 14, 12);
    static final Color SURFACE    = new Color(26, 20, 16);
    static final Color BORDER     = new Color(50, 38, 30);
    static final Color ACCENT     = new Color(184, 115, 51);
    static final Color ACCENT_HOV = new Color(140, 80, 20);
    static final Color TEXT_PRI   = new Color(232, 221, 212);
    static final Color TEXT_SEC   = new Color(120, 100, 88);
    static final Color ERROR_BG   = new Color(60, 20, 20);
    static final Color ERROR_FG   = new Color(220, 100, 100);
    static final Color SUCCESS_BG = new Color(20, 50, 20);
    static final Color SUCCESS_FG = new Color(100, 200, 100);

    static final Font TITLE_FONT = new Font("Georgia",  Font.BOLD,  28);
    static final Font LABEL_FONT = new Font("Georgia",  Font.BOLD,  10);
    static final Font BODY_FONT  = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font MONO_FONT  = new Font("Consolas", Font.BOLD,  22);
    static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    // ── Entry point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Login().show());
    }

    public void show() {
        new LoginFrame().setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Reusable UI helpers
    // ═══════════════════════════════════════════════════════════════════════════

    public static class CardPanel extends JPanel {
        public CardPanel() {
            setBackground(SURFACE);
            setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(BORDER, 8),
                new EmptyBorder(24, 28, 24, 28)
            ));
            setOpaque(true);
        }
    }

    static class RoundBorder extends AbstractBorder {
        private final Color color; private final int radius;
        RoundBorder(Color c, int r) { color = c; radius = r; }
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.draw(new RoundRectangle2D.Float(x, y, w - 1, h - 1, radius, radius));
            g2.dispose();
        }
        public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
    }

    public static class RoundButton extends JButton {
        private final Color bg, hover;
        private final int radius;
        private boolean hovered = false;

        public RoundButton(String text, Color bg, Color hover, int radius) {
            super(text);
            this.bg = bg; this.hover = hover; this.radius = radius;
            setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Georgia", Font.BOLD, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(getPreferredSize().width, 38));
            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited (java.awt.event.MouseEvent e) { hovered = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEnabled() ? (hovered ? hover : bg) : new Color(60, 50, 44));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class GhostButton extends JButton {
        private boolean hovered = false;
        GhostButton(String text) {
            super(text);
            setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false);
            setForeground(TEXT_SEC);
            setFont(SMALL_FONT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true;  setForeground(TEXT_PRI); repaint(); }
                public void mouseExited (java.awt.event.MouseEvent e) { hovered = false; setForeground(TEXT_SEC); repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? BORDER : new Color(40, 32, 26));
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 6, 6));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static JTextField styledField() {
        JTextField f = new JTextField();
        f.setBackground(new Color(22, 18, 14));
        f.setForeground(TEXT_PRI);
        f.setCaretColor(ACCENT);
        f.setFont(BODY_FONT);
        f.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER, 5),
            new EmptyBorder(8, 12, 8, 12)
        ));
        return f;
    }

    static JPasswordField styledPass() {
        JPasswordField f = new JPasswordField();
        f.setBackground(new Color(22, 18, 14));
        f.setForeground(TEXT_PRI);
        f.setCaretColor(ACCENT);
        f.setFont(BODY_FONT);
        f.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER, 5),
            new EmptyBorder(8, 12, 8, 12)
        ));
        return f;
    }

    static JPanel passwordRow(JPasswordField field) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 0));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton eyeBtn = new JButton("👁") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(184, 115, 51, 30));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 5, 5);
                }
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
                FontMetrics fm = g2.getFontMetrics();
                String t = getText();
                g2.setColor(getModel().isRollover() ? ACCENT : TEXT_SEC);
                g2.drawString(t, (getWidth() - fm.stringWidth(t)) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        eyeBtn.setPreferredSize(new Dimension(38, 40));
        eyeBtn.setContentAreaFilled(false); eyeBtn.setBorderPainted(false); eyeBtn.setFocusPainted(false);
        eyeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eyeBtn.setToolTipText("Show / Hide password");

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        wrapper.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER, 5),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        field.setBorder(new EmptyBorder(8, 12, 8, 4));
        field.setBackground(new Color(22, 18, 14));

        JPanel eyePanel = new JPanel(new GridBagLayout());
        eyePanel.setBackground(new Color(22, 18, 14));
        eyePanel.setBorder(new EmptyBorder(0, 0, 0, 6));
        eyePanel.add(eyeBtn);

        wrapper.add(field, BorderLayout.CENTER);
        wrapper.add(eyePanel, BorderLayout.EAST);
        wrapper.setBackground(new Color(22, 18, 14));

        final boolean[] showing = {false};
        eyeBtn.addActionListener(e -> {
            showing[0] = !showing[0];
            field.setEchoChar(showing[0] ? (char) 0 : '•');
            eyeBtn.setText(showing[0] ? "🙈" : "👁");
            field.requestFocusInWindow();
        });
        return wrapper;
    }

    static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(LABEL_FONT);
        l.setForeground(ACCENT);
        return l;
    }

    static JSeparator divider() {
        JSeparator s = new JSeparator();
        s.setForeground(BORDER);
        s.setBackground(BORDER);
        return s;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Role toggle pill
    // ═══════════════════════════════════════════════════════════════════════════
    static class RoleToggle extends JPanel {
        private boolean adminSelected = false;
        private final Color PILL_BG   = new Color(22, 18, 14);
        private final Color ACTIVE_BG = ACCENT;
        private final Color INACTIVE_FG = TEXT_SEC;
        private final Color ACTIVE_FG   = Color.WHITE;
        private final JButton adminBtn;
        private final JButton userBtn;

        RoleToggle() {
            setOpaque(true);
            setLayout(new GridLayout(1, 2, 0, 0));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(BORDER, 18),
                new EmptyBorder(2, 2, 2, 2)
            ));
            setBackground(PILL_BG);
            adminBtn = makeBtn("🔑  Admin");
            userBtn  = makeBtn("🛒  Customer");
            add(adminBtn); add(userBtn);
            adminBtn.addActionListener(e -> select(true));
            userBtn.addActionListener(e  -> select(false));
            select(false);
        }

        private JButton makeBtn(String text) {
            JButton b = new JButton(text) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    boolean active = Boolean.TRUE.equals(getClientProperty("active"));
                    if (active) { g2.setColor(ACTIVE_BG); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16); }
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    g2.setColor(active ? ACTIVE_FG : INACTIVE_FG);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                    g2.dispose();
                }
            };
            b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setBackground(PILL_BG);
            return b;
        }

        void select(boolean admin) {
            adminSelected = admin;
            adminBtn.putClientProperty("active", admin);
            userBtn.putClientProperty("active", !admin);
            adminBtn.repaint(); userBtn.repaint();
        }

        String getSelectedRole() { return adminSelected ? "admin" : "user"; }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Clock panel
    // ═══════════════════════════════════════════════════════════════════════════
    static class ClockPanel extends JPanel {
        private final JLabel dateLabel = new JLabel("", SwingConstants.CENTER);
        private final JLabel timeLabel = new JLabel("", SwingConstants.CENTER);

        ClockPanel() {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            dateLabel.setFont(new Font("Georgia", Font.PLAIN, 11)); dateLabel.setForeground(ACCENT);
            timeLabel.setFont(MONO_FONT); timeLabel.setForeground(TEXT_PRI);
            dateLabel.setAlignmentX(CENTER_ALIGNMENT);
            timeLabel.setAlignmentX(CENTER_ALIGNMENT);
            add(dateLabel); add(Box.createVerticalStrut(2)); add(timeLabel);
            Timer t = new Timer(1000, e -> tick()); t.start(); tick();
        }

        private void tick() {
            Date now = new Date();
            dateLabel.setText(new SimpleDateFormat("EEEE, MMMM d, yyyy").format(now));
            timeLabel.setText(new SimpleDateFormat("hh:mm:ss a").format(now));
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // DB helpers — replaces all HashMap operations
    // ═══════════════════════════════════════════════════════════════════════════

    /** Checks username + password against DB. Returns false if locked. */
    static boolean dbCheckCredentials(String username, String password) {
        String sql = "SELECT 1 FROM users WHERE username=? AND password=? AND is_locked=0 LIMIT 1";
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username); ps.setString(2, password);
            return ps.executeQuery().next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Returns "admin" or "user". */
    static String dbGetRole(String username) {
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT role FROM users WHERE username=? LIMIT 1")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("role");
        } catch (SQLException e) { e.printStackTrace(); }
        return "user";
    }

    /** Returns true if username already exists. */
    static boolean dbUserExists(String username) {
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT 1 FROM users WHERE username=? LIMIT 1")) {
            ps.setString(1, username);
            return ps.executeQuery().next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Inserts new user + 3 security answers in one transaction. */
    static boolean dbCreateAccount(String username, String password,
                                   String favColor, String petName, String birthCity) {
        Connection con = null;
        try {
            con = DBConnector.getConnection();
            con.setAutoCommit(false);
            int uid;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (username, password, role) VALUES (?, ?, 'user')",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, username); ps.setString(2, password);
                ps.executeUpdate();
                ResultSet k = ps.getGeneratedKeys();
                if (!k.next()) throw new SQLException("No key");
                uid = k.getInt(1);
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO security_questions (user_id, question_key, answer) VALUES (?,?,?)")) {
                ps.setInt(1, uid); ps.setString(2, "fav_color");  ps.setString(3, favColor.toLowerCase().trim());  ps.addBatch();
                ps.setInt(1, uid); ps.setString(2, "pet_name");   ps.setString(3, petName.toLowerCase().trim());   ps.addBatch();
                ps.setInt(1, uid); ps.setString(2, "birth_city"); ps.setString(3, birthCity.toLowerCase().trim()); ps.addBatch();
                ps.executeBatch();
            }
            con.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (con != null) try { con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        } finally {
            if (con != null) try { con.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }

    /**
     * Returns the password if all 3 answers match, null otherwise.
     */
    static String dbRecoverPassword(String username, String favColor, String petName, String birthCity) {
        String sql =
            "SELECT u.password FROM users u " +
            "WHERE u.username = ? " +
            "AND (SELECT COUNT(*) FROM security_questions sq WHERE sq.user_id = u.id " +
            "     AND ((sq.question_key='fav_color'  AND sq.answer=?) " +
            "       OR (sq.question_key='pet_name'   AND sq.answer=?) " +
            "       OR (sq.question_key='birth_city' AND sq.answer=?))) = 3 LIMIT 1";
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, favColor.toLowerCase().trim());
            ps.setString(3, petName.toLowerCase().trim());
            ps.setString(4, birthCity.toLowerCase().trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("password");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /** Locks the account in DB after too many failed attempts. */
    static void dbLockAccount(String username) {
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE users SET is_locked=1 WHERE username=?")) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Logs a login attempt to login_attempts table. */
    static void dbLogAttempt(String username, boolean success) {
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "INSERT INTO login_attempts (username, success) VALUES (?, ?)")) {
            ps.setString(1, username);
            ps.setBoolean(2, success);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Login Frame
    // ═══════════════════════════════════════════════════════════════════════════
    class LoginFrame extends JFrame {
        private final JTextField     usernameField = styledField();
        private final JPasswordField passwordField = styledPass();
        private final JLabel         errorLabel    = new JLabel(" ", SwingConstants.CENTER);
        private final RoundButton    loginBtn      = new RoundButton("Sign In", ACCENT, ACCENT_HOV, 8);
        private final RoleToggle     roleToggle    = new RoleToggle();
        private int attempts = 3;

        LoginFrame() {
            super("PrimeCut — Sign In");
            setSize(420, 660);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setResizable(false);

            JPanel root = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setPaint(new GradientPaint(0, 0, new Color(30, 20, 12), 0, getHeight(), BG));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            root.setLayout(new GridBagLayout());
            setContentPane(root);

            JPanel center = new JPanel();
            center.setOpaque(false);
            center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
            center.setPreferredSize(new Dimension(360, 600));

            // Logo
            JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            logoRow.setOpaque(false);
            JLabel logo       = new JLabel("PRIME"); logo.setFont(new Font("Georgia", Font.BOLD, 36)); logo.setForeground(Color.WHITE);
            JLabel logoAccent = new JLabel("CUT");   logoAccent.setFont(new Font("Georgia", Font.BOLD, 36)); logoAccent.setForeground(ACCENT);
            logoRow.add(logo); logoRow.add(logoAccent);

            JLabel tagLine = new JLabel("Meatshop Order System", SwingConstants.CENTER);
            tagLine.setFont(new Font("Segoe UI", Font.PLAIN, 11)); tagLine.setForeground(TEXT_SEC);
            tagLine.setAlignmentX(CENTER_ALIGNMENT);

            center.add(Box.createVerticalStrut(10));
            center.add(logoRow);
            center.add(tagLine);
            center.add(Box.createVerticalStrut(14));
            center.add(new ClockPanel());
            center.add(Box.createVerticalStrut(20));

            // Card
            CardPanel card = new CardPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setAlignmentX(CENTER_ALIGNMENT);
            card.setMaximumSize(new Dimension(360, 430));

            JLabel welcome = new JLabel("Welcome back", SwingConstants.CENTER);
            welcome.setFont(new Font("Georgia", Font.BOLD, 20)); welcome.setForeground(Color.WHITE);
            welcome.setAlignmentX(CENTER_ALIGNMENT); welcome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
            JLabel welcomeSub = new JLabel("Sign in to your account", SwingConstants.CENTER);
            welcomeSub.setFont(new Font("Segoe UI", Font.PLAIN, 11)); welcomeSub.setForeground(TEXT_SEC);
            welcomeSub.setAlignmentX(CENTER_ALIGNMENT); welcomeSub.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

            card.add(welcome); card.add(Box.createVerticalStrut(2)); card.add(welcomeSub);
            card.add(Box.createVerticalStrut(14));
            card.add(fieldLabel("Sign in as")); card.add(Box.createVerticalStrut(6));
            roleToggle.setAlignmentX(LEFT_ALIGNMENT);
            card.add(roleToggle);
            card.add(Box.createVerticalStrut(14)); card.add(divider()); card.add(Box.createVerticalStrut(14));
            card.add(fieldLabel("Username")); card.add(Box.createVerticalStrut(4)); card.add(usernameField);
            card.add(Box.createVerticalStrut(12));
            card.add(fieldLabel("Password")); card.add(Box.createVerticalStrut(4)); card.add(passwordRow(passwordField));
            card.add(Box.createVerticalStrut(12));

            errorLabel.setFont(SMALL_FONT); errorLabel.setForeground(ERROR_FG);
            errorLabel.setOpaque(true); errorLabel.setBackground(ERROR_BG);
            errorLabel.setBorder(new EmptyBorder(6, 10, 6, 10)); errorLabel.setVisible(false);
            card.add(errorLabel); card.add(Box.createVerticalStrut(6));

            loginBtn.setAlignmentX(CENTER_ALIGNMENT);
            loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            card.add(loginBtn); card.add(Box.createVerticalStrut(14));
            card.add(divider()); card.add(Box.createVerticalStrut(12));

            JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
            btnRow.setOpaque(false);
            GhostButton createBtn = new GhostButton("Create Account");
            GhostButton forgotBtn = new GhostButton("Forgot Password");
            btnRow.add(createBtn); btnRow.add(forgotBtn);
            card.add(btnRow);

            center.add(card);
            JLabel copy = new JLabel("© 2025 PrimeCut Meatshop", SwingConstants.CENTER);
            copy.setFont(new Font("Segoe UI", Font.PLAIN, 10)); copy.setForeground(new Color(60, 48, 40));
            copy.setAlignmentX(CENTER_ALIGNMENT);
            center.add(Box.createVerticalStrut(16)); center.add(copy);
            root.add(center);

            loginBtn.addActionListener(e -> handleLogin());
            passwordField.addActionListener(e -> handleLogin());
            createBtn.addActionListener(e -> { dispose(); new CreateAccountFrame().setVisible(true); });
            forgotBtn.addActionListener(e -> { dispose(); new ForgotPasswordFrame().setVisible(true); });
        }

        private void handleLogin() {
            String user         = usernameField.getText().trim();
            String pass         = new String(passwordField.getPassword());
            String selectedRole = roleToggle.getSelectedRole();

            if (user.isEmpty() || pass.isEmpty()) { showError("Please enter username and password."); return; }

            if (!dbCheckCredentials(user, pass)) {
                dbLogAttempt(user, false);
                attempts--;
                if (attempts == 0) {
                    dbLockAccount(user);
                    loginBtn.setEnabled(false);
                    showError("Account locked. Too many failed attempts.");
                } else {
                    showError("Invalid credentials. " + attempts + " attempt"
                        + (attempts != 1 ? "s" : "") + " remaining.");
                }
                return;
            }

            String actualRole = dbGetRole(user);
            if ("admin".equals(selectedRole) && !"admin".equals(actualRole)) {
                showError("This account does not have Admin privileges.");
                return;
            }

            dbLogAttempt(user, true);
            Session.currentUser = user;
            Session.role        = selectedRole;
            dispose();
            new ParentForm();
        }

        private void showError(String msg) {
            errorLabel.setText(msg); errorLabel.setVisible(true); revalidate(); repaint();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Create Account — 3-step wizard
    // ═══════════════════════════════════════════════════════════════════════════
    class CreateAccountFrame extends JFrame {
        private final CardLayout cardLayout = new CardLayout();
        private final JPanel     cardPanel  = new JPanel(cardLayout);
        private int currentStep = 0;

        private final JTextField     newUser  = styledField();
        private final JPasswordField newPass  = styledPass();
        private final JPasswordField confPass = styledPass();
        private final JTextField ans1 = styledField();
        private final JTextField ans2 = styledField();
        private final JTextField ans3 = styledField();
        private final JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER);
        private final JLabel[] stepLabels = new JLabel[3];
        private final JPanel[] dotPanels  = new JPanel[3];

        CreateAccountFrame() {
            super("PrimeCut — Create Account");
            setSize(460, 620);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            setResizable(false);

            JPanel root = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setPaint(new GradientPaint(0, 0, new Color(20, 16, 10), 0, getHeight(), BG));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            root.setLayout(new GridBagLayout());
            setContentPane(root);

            JPanel wrapper = new JPanel();
            wrapper.setOpaque(false);
            wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
            wrapper.setPreferredSize(new Dimension(400, 580));

            JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            logoRow.setOpaque(false);
            JLabel l1 = new JLabel("PRIME"); l1.setFont(new Font("Georgia", Font.BOLD, 28)); l1.setForeground(Color.WHITE);
            JLabel l2 = new JLabel("CUT");   l2.setFont(new Font("Georgia", Font.BOLD, 28)); l2.setForeground(ACCENT);
            logoRow.add(l1); logoRow.add(l2);
            wrapper.add(Box.createVerticalStrut(10)); wrapper.add(logoRow);

            JLabel sub = new JLabel("Create Account (Customer)", SwingConstants.CENTER);
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 11)); sub.setForeground(TEXT_SEC); sub.setAlignmentX(CENTER_ALIGNMENT);
            wrapper.add(sub); wrapper.add(Box.createVerticalStrut(20));
            wrapper.add(buildStepIndicator()); wrapper.add(Box.createVerticalStrut(16));

            errorLabel.setFont(SMALL_FONT); errorLabel.setForeground(ERROR_FG);
            errorLabel.setOpaque(true); errorLabel.setBackground(ERROR_BG);
            errorLabel.setBorder(new EmptyBorder(6, 10, 6, 10));
            errorLabel.setMaximumSize(new Dimension(400, 32)); errorLabel.setAlignmentX(CENTER_ALIGNMENT);
            errorLabel.setVisible(false);

            cardPanel.setOpaque(false);
            cardPanel.add(buildStep1(), "0");
            cardPanel.add(buildStep2(), "1");
            cardPanel.add(buildStep3(), "2");
            cardPanel.setMaximumSize(new Dimension(400, 360)); cardPanel.setAlignmentX(CENTER_ALIGNMENT);

            wrapper.add(errorLabel); wrapper.add(Box.createVerticalStrut(6)); wrapper.add(cardPanel);
            wrapper.add(Box.createVerticalStrut(12));

            JPanel navRow = new JPanel(new GridLayout(1, 2, 10, 0));
            navRow.setOpaque(false); navRow.setMaximumSize(new Dimension(400, 42)); navRow.setAlignmentX(CENTER_ALIGNMENT);
            GhostButton backBtn = new GhostButton("← Back");
            RoundButton nextBtn = new RoundButton("Continue →", ACCENT, ACCENT_HOV, 8);
            navRow.add(backBtn); navRow.add(nextBtn);
            wrapper.add(navRow);
            root.add(wrapper);

            backBtn.addActionListener(e -> {
                if (currentStep == 0) { dispose(); new Login().show(); }
                else { currentStep--; refreshStep(); cardLayout.show(cardPanel, "" + currentStep); }
            });

            nextBtn.addActionListener(e -> {
                clearError();
                if (!validateStep()) return;
                if (currentStep < 2) {
                    currentStep++;
                    refreshStep();
                    cardLayout.show(cardPanel, "" + currentStep);
                    if (currentStep == 2) { nextBtn.setText("Create Account"); populateConfirm(); }
                } else {
                    submitAccount();
                }
            });
        }

        private boolean validateStep() {
            if (currentStep == 0) {
                if (newUser.getText().trim().isEmpty())             return showErr("Username is required.");
                if (dbUserExists(newUser.getText().trim()))         return showErr("Username already taken.");
                if (new String(newPass.getPassword()).length() < 4) return showErr("Password must be at least 4 characters.");
                if (!new String(newPass.getPassword()).equals(new String(confPass.getPassword()))) return showErr("Passwords do not match.");
            }
            if (currentStep == 1) {
                if (ans1.getText().trim().isEmpty() || ans2.getText().trim().isEmpty() || ans3.getText().trim().isEmpty())
                    return showErr("All security questions must be answered.");
            }
            return true;
        }

        private boolean showErr(String msg) { errorLabel.setText(msg); errorLabel.setVisible(true); revalidate(); repaint(); return false; }
        private void clearError() { errorLabel.setVisible(false); }

        private void submitAccount() {
            String u = newUser.getText().trim();
            String p = new String(newPass.getPassword());
            boolean ok = dbCreateAccount(u, p, ans1.getText(), ans2.getText(), ans3.getText());
            if (!ok) { showErr("Could not save account. Check database connection."); return; }
            JOptionPane.showMessageDialog(this, "Account created! Welcome, " + u + "!", "Success", JOptionPane.INFORMATION_MESSAGE);
            Session.currentUser = u;
            Session.role        = "user";
            dispose();
            new ParentForm();
        }

        private JPanel confirmPanel;
        private void populateConfirm() {
            confirmPanel.removeAll();
            confirmPanel.setLayout(new BoxLayout(confirmPanel, BoxLayout.Y_AXIS));
            JLabel h = new JLabel("Review your details");
            h.setFont(new Font("Georgia", Font.BOLD, 18)); h.setForeground(Color.WHITE);
            confirmPanel.add(h); confirmPanel.add(Box.createVerticalStrut(14));
            String[][] rows = {
                {"Username",   newUser.getText()},
                {"Password",   "•".repeat(new String(newPass.getPassword()).length())},
                {"Role",       "Customer"},
                {"Fav. Color", ans1.getText()},
                {"Pet's Name", ans2.getText()},
                {"City",       ans3.getText()},
            };
            for (String[] row : rows) {
                JPanel r = new JPanel(new BorderLayout());
                r.setOpaque(false); r.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
                JLabel k = new JLabel(row[0]); k.setFont(SMALL_FONT); k.setForeground(TEXT_SEC);
                JLabel v = new JLabel(row[1]); v.setFont(BODY_FONT);  v.setForeground(TEXT_PRI);
                v.setHorizontalAlignment(SwingConstants.RIGHT);
                r.add(k, BorderLayout.WEST); r.add(v, BorderLayout.EAST);
                r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
                confirmPanel.add(r); confirmPanel.add(Box.createVerticalStrut(2));
            }
            confirmPanel.revalidate(); confirmPanel.repaint();
        }

        private JPanel buildStep1() {
            CardPanel p = new CardPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            JLabel h = new JLabel("Step 1 — Credentials");
            h.setFont(new Font("Georgia", Font.BOLD, 18)); h.setForeground(Color.WHITE);
            p.add(h); p.add(Box.createVerticalStrut(16));
            p.add(fieldLabel("Username")); p.add(Box.createVerticalStrut(4)); p.add(newUser); p.add(Box.createVerticalStrut(10));
            p.add(fieldLabel("Password")); p.add(Box.createVerticalStrut(4)); p.add(passwordRow(newPass)); p.add(Box.createVerticalStrut(10));
            p.add(fieldLabel("Confirm Password")); p.add(Box.createVerticalStrut(4)); p.add(passwordRow(confPass));
            return p;
        }

        private JPanel buildStep2() {
            CardPanel p = new CardPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            JLabel h = new JLabel("Step 2 — Security Questions");
            h.setFont(new Font("Georgia", Font.BOLD, 18)); h.setForeground(Color.WHITE);
            JLabel sub = new JLabel("Used to recover your password");
            sub.setFont(SMALL_FONT); sub.setForeground(TEXT_SEC);
            p.add(h); p.add(Box.createVerticalStrut(4)); p.add(sub); p.add(Box.createVerticalStrut(16));
            p.add(fieldLabel("Favorite color?"));  p.add(Box.createVerticalStrut(4)); p.add(ans1); p.add(Box.createVerticalStrut(10));
            p.add(fieldLabel("Pet's name?"));       p.add(Box.createVerticalStrut(4)); p.add(ans2); p.add(Box.createVerticalStrut(10));
            p.add(fieldLabel("City of birth?"));    p.add(Box.createVerticalStrut(4)); p.add(ans3);
            return p;
        }

        private JPanel buildStep3() {
            confirmPanel = new CardPanel();
            confirmPanel.setLayout(new BoxLayout(confirmPanel, BoxLayout.Y_AXIS));
            return confirmPanel;
        }

        private JPanel buildStepIndicator() {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            row.setOpaque(false);
            String[] labels = {"Credentials", "Security", "Confirm"};
            for (int i = 0; i < 3; i++) {
                final int idx = i;
                JPanel dot = new JPanel() {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        if (idx < currentStep)       g2.setColor(ACCENT);
                        else if (idx == currentStep) g2.setColor(Color.WHITE);
                        else                          g2.setColor(new Color(45, 35, 28));
                        g2.fillOval(0, 0, 26, 26);
                        g2.setColor(idx <= currentStep ? new Color(20, 14, 10) : TEXT_SEC);
                        g2.setFont(new Font("Georgia", Font.BOLD, 11));
                        String t = idx < currentStep ? "✓" : String.valueOf(idx + 1);
                        FontMetrics fm = g2.getFontMetrics();
                        g2.drawString(t, 13 - fm.stringWidth(t) / 2, 13 + fm.getAscent() / 2 - 1);
                        g2.dispose();
                    }
                };
                dot.setOpaque(false); dot.setPreferredSize(new Dimension(26, 26));
                dotPanels[i] = dot;
                JLabel lbl = new JLabel(labels[i], SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 10)); lbl.setForeground(TEXT_SEC);
                stepLabels[i] = lbl;
                JPanel col = new JPanel();
                col.setOpaque(false); col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
                dot.setAlignmentX(CENTER_ALIGNMENT); lbl.setAlignmentX(CENTER_ALIGNMENT);
                col.add(dot); col.add(Box.createVerticalStrut(3)); col.add(lbl);
                row.add(col);
                if (i < 2) {
                    JPanel line = new JPanel() {
                        @Override protected void paintComponent(Graphics g) {
                            g.setColor(idx < currentStep ? ACCENT : BORDER);
                            g.fillRect(0, 10, getWidth(), 2);
                        }
                    };
                    line.setOpaque(false); line.setPreferredSize(new Dimension(60, 26));
                    row.add(line);
                }
            }
            return row;
        }

        private void refreshStep() {
            for (int i = 0; i < 3; i++) {
                stepLabels[i].setForeground(i == currentStep ? TEXT_PRI : TEXT_SEC);
                dotPanels[i].repaint();
            }
            revalidate(); repaint();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Forgot Password Frame
    // ═══════════════════════════════════════════════════════════════════════════
    class ForgotPasswordFrame extends JFrame {
        private final JTextField userField = styledField();
        private final JTextField ans1      = styledField();
        private final JTextField ans2      = styledField();
        private final JTextField ans3      = styledField();
        private final JLabel     msgLabel  = new JLabel(" ", SwingConstants.CENTER);

        ForgotPasswordFrame() {
            super("PrimeCut — Password Recovery");
            setSize(420, 560);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            setResizable(false);

            JPanel root = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setPaint(new GradientPaint(0, 0, new Color(22, 12, 12), 0, getHeight(), BG));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            root.setLayout(new GridBagLayout());
            setContentPane(root);

            JPanel wrapper = new JPanel();
            wrapper.setOpaque(false);
            wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
            wrapper.setPreferredSize(new Dimension(360, 500));

            JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            logoRow.setOpaque(false);
            JLabel l1 = new JLabel("PRIME"); l1.setFont(new Font("Georgia", Font.BOLD, 26)); l1.setForeground(Color.WHITE);
            JLabel l2 = new JLabel("CUT");   l2.setFont(new Font("Georgia", Font.BOLD, 26)); l2.setForeground(ACCENT);
            logoRow.add(l1); logoRow.add(l2);
            wrapper.add(Box.createVerticalStrut(10)); wrapper.add(logoRow);
            JLabel sub = new JLabel("Password Recovery", SwingConstants.CENTER);
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 11)); sub.setForeground(TEXT_SEC); sub.setAlignmentX(CENTER_ALIGNMENT);
            wrapper.add(sub); wrapper.add(Box.createVerticalStrut(20));

            CardPanel card = new CardPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setAlignmentX(CENTER_ALIGNMENT); card.setMaximumSize(new Dimension(360, 380));

            JLabel h = new JLabel("Verify Your Identity");
            h.setFont(new Font("Georgia", Font.BOLD, 18)); h.setForeground(Color.WHITE);
            card.add(h); card.add(Box.createVerticalStrut(16));
            card.add(fieldLabel("Username")); card.add(Box.createVerticalStrut(4)); card.add(userField); card.add(Box.createVerticalStrut(10));
            card.add(divider()); card.add(Box.createVerticalStrut(10));
            card.add(fieldLabel("Favorite color?"));  card.add(Box.createVerticalStrut(4)); card.add(ans1); card.add(Box.createVerticalStrut(10));
            card.add(fieldLabel("Pet's name?"));       card.add(Box.createVerticalStrut(4)); card.add(ans2); card.add(Box.createVerticalStrut(10));
            card.add(fieldLabel("City of birth?"));    card.add(Box.createVerticalStrut(4)); card.add(ans3); card.add(Box.createVerticalStrut(12));

            msgLabel.setFont(SMALL_FONT); msgLabel.setBorder(new EmptyBorder(6, 10, 6, 10));
            msgLabel.setOpaque(true); msgLabel.setVisible(false);
            card.add(msgLabel);
            wrapper.add(card); wrapper.add(Box.createVerticalStrut(12));

            JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
            btnRow.setOpaque(false); btnRow.setMaximumSize(new Dimension(360, 42)); btnRow.setAlignmentX(CENTER_ALIGNMENT);
            GhostButton backBtn    = new GhostButton("← Sign In");
            RoundButton recoverBtn = new RoundButton("Recover Password", ACCENT, ACCENT_HOV, 8);
            btnRow.add(backBtn); btnRow.add(recoverBtn);
            wrapper.add(btnRow);
            root.add(wrapper);

            backBtn.addActionListener(e -> { dispose(); new Login().show(); });
            recoverBtn.addActionListener(e -> recover());
        }

        private void recover() {
            String u = userField.getText().trim();
            String recovered = dbRecoverPassword(u, ans1.getText(), ans2.getText(), ans3.getText());
            if (recovered != null) {
                showMsg("Your password is: " + recovered, true);
            } else {
                showMsg("User not found or answers are incorrect.", false);
            }
        }

        private void showMsg(String msg, boolean success) {
            msgLabel.setText(msg);
            msgLabel.setForeground(success ? SUCCESS_FG : ERROR_FG);
            msgLabel.setBackground(success ? SUCCESS_BG : ERROR_BG);
            msgLabel.setVisible(true); revalidate(); repaint();
        }
    }
}