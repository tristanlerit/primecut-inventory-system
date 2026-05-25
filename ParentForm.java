import java.awt.*;
import java.awt.geom.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;

public class ParentForm {

    private JFrame frame;
    private JPanel contentArea;
    private CardLayout cardLayout;

    static final String NAV_ORDERS    = "Orders";
    static final String NAV_PRODUCTS  = "Products";
    static final String NAV_CUSTOMERS = "Customers";
    static final String NAV_REPORTS   = "Reports";
    static final String NAV_HISTORY   = "History";

    public ParentForm() {
        initialize();
        frame.setVisible(true);
    }

    private void initialize() {
        boolean isAdmin = Session.isAdmin();
        ThemeManager tm = ThemeManager.get();

        frame = new JFrame("PrimeCut — " + (isAdmin ? "Admin" : "Customer") + " Portal");
        frame.setSize(1200, 760);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(960, 640));

        // ── Root — repaints on theme change ──────────────────────────────────
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(tm.bg()); g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        frame.setContentPane(root);
        tm.addListener(() -> { root.repaint(); SwingUtilities.updateComponentTreeUI(frame); frame.repaint(); });

        // ── Top bar ───────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(tm.topBar()); g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(tm.border()); g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        topBar.setPreferredSize(new Dimension(0, 58));
        topBar.setBorder(new EmptyBorder(0, 24, 0, 20));
        topBar.setOpaque(false);

        // Logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoPanel.setOpaque(false);
        JLabel logoA   = new JLabel("PRIME");
        logoA.setFont(new Font("Georgia", Font.BOLD, 24));
        JLabel logoB   = new JLabel("CUT");
        logoB.setFont(new Font("Georgia", Font.BOLD, 24)); logoB.setForeground(tm.accent());
        JLabel logoSub = new JLabel("  " + (isAdmin ? "Admin Dashboard" : "Order System"));
        logoSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        logoPanel.add(logoA); logoPanel.add(logoB); logoPanel.add(logoSub);
        tm.addListener(() -> {
            logoA.setForeground(tm.textPri());
            logoSub.setForeground(tm.textSec());
        });
        logoA.setForeground(tm.textPri());
        logoSub.setForeground(tm.textSec());

        // Clock
        JPanel clockPanel = new JPanel(new GridBagLayout());
        clockPanel.setOpaque(false);
        JLabel dateLabel = new JLabel();
        dateLabel.setFont(new Font("Georgia", Font.PLAIN, 11));
        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Consolas", Font.BOLD, 16));
        JPanel clockInner = new JPanel(); clockInner.setOpaque(false);
        clockInner.setLayout(new BoxLayout(clockInner, BoxLayout.Y_AXIS));
        dateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        clockInner.add(dateLabel); clockInner.add(timeLabel);
        clockPanel.add(clockInner);
        Runnable clockTick = () -> {
            Date now = new Date();
            dateLabel.setText(new SimpleDateFormat("EEEE, MMMM d, yyyy").format(now));
            timeLabel.setText(new SimpleDateFormat("hh:mm:ss a").format(now));
            dateLabel.setForeground(tm.accent());
            timeLabel.setForeground(tm.textPri());
        };
        Timer clockTimer = new Timer(1000, e -> clockTick.run());
        clockTimer.start();
        clockTick.run();
        tm.addListener(clockTick);

        // User info
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userPanel.setOpaque(false);

        JLabel roleBadge = new JLabel(isAdmin ? " ADMIN " : " CUSTOMER ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg2 = isAdmin ? new Color(184, 115, 51, 40) : new Color(60, 120, 200, 40);
                Color fg2 = isAdmin ? tm.accent()                  : new Color(100, 160, 240);
                g2.setColor(bg2); g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.setColor(fg2); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, getHeight(), getHeight());
                g2.dispose(); super.paintComponent(g);
            }
        };
        roleBadge.setForeground(isAdmin ? tm.accent() : new Color(100, 160, 240));
        roleBadge.setFont(new Font("Georgia", Font.BOLD, 9));
        roleBadge.setOpaque(false); roleBadge.setBorder(new EmptyBorder(3, 6, 3, 6));

        JPanel avatar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isAdmin ? tm.accent() : new Color(60, 120, 200));
                g2.fillOval(0, 0, 32, 32);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Georgia", Font.BOLD, 14));
                String initial = Session.currentUser != null ? Session.currentUser.substring(0, 1).toUpperCase() : "?";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initial, 16 - fm.stringWidth(initial) / 2, 16 + fm.getAscent() / 2 - 1);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(32, 32)); avatar.setOpaque(false);

        JPanel userInfo = new JPanel(); userInfo.setOpaque(false);
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        JLabel usernameLabel = new JLabel(Session.currentUser != null ? Session.currentUser : "Guest");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel onlineLabel = new JLabel("● Online");
        onlineLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10)); onlineLabel.setForeground(new Color(100, 200, 100));
        userInfo.add(usernameLabel); userInfo.add(onlineLabel);
        tm.addListener(() -> usernameLabel.setForeground(tm.textPri()));
        usernameLabel.setForeground(tm.textPri());

        // ── Theme toggle button ───────────────────────────────────────────────
        JButton themeBtn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(tm.border());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                String icon = tm.isDark() ? "☀ Light" : "🌙 Dark";
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.setColor(tm.textPri());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(icon, (getWidth() - fm.stringWidth(icon)) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        themeBtn.setPreferredSize(new Dimension(84, 28));
        themeBtn.setContentAreaFilled(false); themeBtn.setBorderPainted(false); themeBtn.setFocusPainted(false);
        themeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        themeBtn.setToolTipText("Toggle Light / Dark mode");
        themeBtn.addActionListener(e -> { tm.toggle(); themeBtn.repaint(); });
        tm.addListener(themeBtn::repaint);

        userPanel.add(themeBtn);
        userPanel.add(roleBadge); userPanel.add(avatar); userPanel.add(userInfo);
        topBar.add(logoPanel, BorderLayout.WEST);
        topBar.add(clockPanel, BorderLayout.CENTER);
        topBar.add(userPanel, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ── Body ──────────────────────────────────────────────────────────────
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        root.add(body, BorderLayout.CENTER);

        // ── Sidebar ───────────────────────────────────────────────────────────
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(tm.sidebar()); g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(tm.border());  g.fillRect(getWidth() - 1, 0, 1, getHeight());
            }
        };
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(false); sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));
        tm.addListener(sidebar::repaint);

        JLabel navLabel = new JLabel("NAVIGATION");
        navLabel.setFont(new Font("Georgia", Font.PLAIN, 9));
        navLabel.setBorder(new EmptyBorder(0, 20, 10, 0)); navLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        tm.addListener(() -> navLabel.setForeground(tm.textSec()));
        navLabel.setForeground(tm.textSec());
        sidebar.add(navLabel);

        // ── Card layout ───────────────────────────────────────────────────────
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setOpaque(false);

        contentArea.add(new OrdersPanel(),         NAV_ORDERS);
        contentArea.add(new ReceiptHistoryPanel(), NAV_HISTORY);

        if (isAdmin) {
            contentArea.add(new ProductsPanel(),  NAV_PRODUCTS);
            contentArea.add(new CustomersPanel(), NAV_CUSTOMERS);
            contentArea.add(new ReportsPanel(),   NAV_REPORTS);
        }

        // ── Nav items ─────────────────────────────────────────────────────────
        String[][] allNavItems = {
            {"📋", "Orders",    NAV_ORDERS},
            {"🧾", "History",   NAV_HISTORY},
            {"🥩", "Products",  NAV_PRODUCTS},
            {"👥", "Customers", NAV_CUSTOMERS},
            {"📊", "Reports",   NAV_REPORTS},
        };

        java.util.List<String[]> visibleItems = new java.util.ArrayList<>();
        for (String[] item : allNavItems) {
            boolean adminOnly = item[2].equals(NAV_PRODUCTS)
                             || item[2].equals(NAV_CUSTOMERS)
                             || item[2].equals(NAV_REPORTS);
            if (adminOnly && !isAdmin) continue;
            visibleItems.add(item);
        }

        JButton[] navBtns = new JButton[visibleItems.size()];
        for (int i = 0; i < visibleItems.size(); i++) {
            final int idx    = i;
            final String key = visibleItems.get(i)[2];
            JButton btn = buildNavButton(visibleItems.get(i)[0], visibleItems.get(i)[1], i == 0);
            navBtns[i] = btn;
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.addActionListener(e -> {
                cardLayout.show(contentArea, key);
                for (int j = 0; j < navBtns.length; j++)
                    setNavActive(navBtns[j], j == idx);
            });
            sidebar.add(btn); sidebar.add(Box.createVerticalStrut(2));
        }

        // ── Tools section ─────────────────────────────────────────────────────
        sidebar.add(Box.createVerticalStrut(14));
        JSeparator toolsDivider = new JSeparator() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(tm.border()); g.fillRect(0, getHeight()/2, getWidth(), 1);
            }
        };
        toolsDivider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        toolsDivider.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(toolsDivider);
        sidebar.add(Box.createVerticalStrut(10));

        JLabel toolsLabel = new JLabel("TOOLS");
        toolsLabel.setFont(new Font("Georgia", Font.PLAIN, 9));
        toolsLabel.setBorder(new EmptyBorder(0, 20, 8, 0));
        toolsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        tm.addListener(() -> toolsLabel.setForeground(tm.textSec()));
        toolsLabel.setForeground(tm.textSec());
        sidebar.add(toolsLabel);

        JButton calcBtn = buildNavButton("🧮", "Calculator", false);
        calcBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        calcBtn.addActionListener(e -> CalculatorPanel.openDialog(frame));
        sidebar.add(calcBtn);

        // ── Logout ────────────────────────────────────────────────────────────
        sidebar.add(Box.createVerticalGlue());
        JSeparator divider = new JSeparator() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(tm.border()); g.fillRect(0, getHeight()/2, getWidth(), 1);
            }
        };
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(divider); sidebar.add(Box.createVerticalStrut(12));

        JButton logoutBtn = buildNavButton("🚪", "Logout", false);
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> {
            frame.dispose();
            Session.currentUser = null;
            Session.role        = null;
            Login.main(null);
        });
        sidebar.add(logoutBtn);

        body.add(sidebar, BorderLayout.WEST);
        body.add(contentArea, BorderLayout.CENTER);
        cardLayout.show(contentArea, NAV_ORDERS);
    }

    private JButton buildNavButton(String icon, String label, boolean active) {
        ThemeManager tm = ThemeManager.get();
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean isActive = Boolean.TRUE.equals(getClientProperty("active"));
                boolean isLogout = label.equals("Logout");
                Color activeColor = isLogout ? new Color(200, 80, 60) : tm.accent();
                Color textActive  = isLogout ? new Color(220, 100, 80) : tm.textPri();
                if (isActive) {
                    g2.setColor(new Color(activeColor.getRed(), activeColor.getGreen(), activeColor.getBlue(), 30));
                    g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 8, 8);
                    g2.setColor(activeColor); g2.fillRect(0, 0, 3, getHeight());
                }
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                g2.setColor(isActive ? activeColor : tm.textSec());
                g2.drawString(icon, 20, getHeight() / 2 + 6);
                g2.setFont(new Font("Segoe UI", isActive ? Font.BOLD : Font.PLAIN, 13));
                g2.setColor(isActive ? textActive : tm.textSec());
                g2.drawString(label, 46, getHeight() / 2 + 5);
                g2.dispose();
            }
        };
        btn.putClientProperty("active", active);
        btn.setPreferredSize(new Dimension(200, 42));
        btn.setMaximumSize(new Dimension(200, 42));
        btn.setBorderPainted(false); btn.setContentAreaFilled(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ThemeManager.get().addListener(btn::repaint);
        return btn;
    }

    private void setNavActive(JButton btn, boolean active) {
        btn.putClientProperty("active", active); btn.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ParentForm::new);
    }
}