import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * ProfilePanel — lets any user:
 *   • See their account details
 *   • Change their password (requires old password)
 *   • Admins can also see login attempt stats
 */
public class ProfilePanel extends JPanel {

    static final Color SURFACE  = new Color(26, 20, 16);
    static final Color BORDER   = new Color(50, 38, 30);
    static final Color ACCENT   = new Color(184, 115, 51);
    static final Color TEXT_PRI = new Color(232, 221, 212);
    static final Color TEXT_SEC = new Color(120, 100, 88);
    static final Color ERROR_BG = new Color(60, 20, 20);
    static final Color ERROR_FG = new Color(220, 100, 100);
    static final Color OK_BG    = new Color(20, 50, 20);
    static final Color OK_FG    = new Color(100, 200, 100);

    private final JPasswordField oldPassField  = Login.styledPass();
    private final JPasswordField newPassField  = Login.styledPass();
    private final JPasswordField confPassField = Login.styledPass();
    private final JLabel         msgLabel      = new JLabel(" ", SwingConstants.CENTER);

    public ProfilePanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setPreferredSize(new Dimension(560, 600));

        // ── Page title ────────────────────────────────────────────────────────
        JLabel pageTitle = new JLabel("My Profile");
        pageTitle.setFont(new Font("Georgia", Font.BOLD, 22));
        pageTitle.setForeground(Color.WHITE);
        pageTitle.setAlignmentX(LEFT_ALIGNMENT);
        JLabel pageSub = new JLabel("Manage your account settings.");
        pageSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pageSub.setForeground(TEXT_SEC);
        pageSub.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(pageTitle);
        wrapper.add(Box.createVerticalStrut(2));
        wrapper.add(pageSub);
        wrapper.add(Box.createVerticalStrut(20));

        // ── Account info card ─────────────────────────────────────────────────
        Login.CardPanel infoCard = new Login.CardPanel();
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setAlignmentX(LEFT_ALIGNMENT);
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JLabel infoTitle = new JLabel("Account Info");
        infoTitle.setFont(new Font("Georgia", Font.BOLD, 16));
        infoTitle.setForeground(Color.WHITE);
        infoCard.add(infoTitle);
        infoCard.add(Box.createVerticalStrut(14));

        String[][] infoRows = {
            {"Username",     Session.currentUser != null ? Session.currentUser : "—"},
            {"Role",         Session.isAdmin() ? "Administrator" : "Customer"},
            {"Account",      "Active"},
        };

        if (Session.isAdmin()) {
            // Fetch login attempt count from DB
            int attempts = fetchAttemptCount();
            String[][] adminRows = {
                {"Username",       Session.currentUser != null ? Session.currentUser : "—"},
                {"Role",           "Administrator"},
                {"Account",        "Active"},
                {"Login Attempts", attempts + " recorded"},
            };
            for (String[] row : adminRows) addInfoRow(infoCard, row[0], row[1]);
        } else {
            for (String[] row : infoRows) addInfoRow(infoCard, row[0], row[1]);
        }

        wrapper.add(infoCard);
        wrapper.add(Box.createVerticalStrut(16));

        // ── Change password card ───────────────────────────────────────────────
        Login.CardPanel passCard = new Login.CardPanel();
        passCard.setLayout(new BoxLayout(passCard, BoxLayout.Y_AXIS));
        passCard.setAlignmentX(LEFT_ALIGNMENT);
        passCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));

        JLabel passTitle = new JLabel("Change Password");
        passTitle.setFont(new Font("Georgia", Font.BOLD, 16));
        passTitle.setForeground(Color.WHITE);
        JLabel passSub = new JLabel("You must enter your current password to confirm the change.");
        passSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        passSub.setForeground(TEXT_SEC);

        passCard.add(passTitle);
        passCard.add(Box.createVerticalStrut(3));
        passCard.add(passSub);
        passCard.add(Box.createVerticalStrut(16));

        passCard.add(Login.fieldLabel("Current Password"));
        passCard.add(Box.createVerticalStrut(4));
        passCard.add(Login.passwordRow(oldPassField));
        passCard.add(Box.createVerticalStrut(10));

        passCard.add(Login.fieldLabel("New Password"));
        passCard.add(Box.createVerticalStrut(4));
        passCard.add(Login.passwordRow(newPassField));
        passCard.add(Box.createVerticalStrut(10));

        passCard.add(Login.fieldLabel("Confirm New Password"));
        passCard.add(Box.createVerticalStrut(4));
        passCard.add(Login.passwordRow(confPassField));
        passCard.add(Box.createVerticalStrut(12));

        // Strength meter
        JPanel strengthRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        strengthRow.setOpaque(false);
        JLabel strengthLbl = new JLabel("Password strength: ");
        strengthLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        strengthLbl.setForeground(TEXT_SEC);
        JLabel strengthVal = new JLabel("—");
        strengthVal.setFont(new Font("Segoe UI", Font.BOLD, 11));
        strengthVal.setForeground(TEXT_SEC);
        strengthRow.add(strengthLbl);
        strengthRow.add(strengthVal);
        passCard.add(strengthRow);
        passCard.add(Box.createVerticalStrut(8));

        newPassField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
            void update() {
                String p = new String(newPassField.getPassword());
                if (p.length() < 4)       { strengthVal.setText("Weak");   strengthVal.setForeground(new Color(220,80,60));   }
                else if (p.length() < 8)  { strengthVal.setText("Fair");   strengthVal.setForeground(new Color(220,180,60));  }
                else if (p.length() < 12) { strengthVal.setText("Good");   strengthVal.setForeground(new Color(100,200,100)); }
                else                       { strengthVal.setText("Strong"); strengthVal.setForeground(new Color(60,220,120));  }
            }
        });

        msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        msgLabel.setOpaque(true);
        msgLabel.setBorder(new EmptyBorder(6,10,6,10));
        msgLabel.setVisible(false);
        passCard.add(msgLabel);
        passCard.add(Box.createVerticalStrut(10));

        Login.RoundButton changeBtn = new Login.RoundButton("Update Password", ACCENT, new Color(140,80,20), 8);
        changeBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        changeBtn.setAlignmentX(LEFT_ALIGNMENT);
        passCard.add(changeBtn);

        wrapper.add(passCard);

        // ── Events ────────────────────────────────────────────────────────────
        changeBtn.addActionListener(e -> handleChangePassword());

        add(wrapper);
    }

    // ── Handle password change ────────────────────────────────────────────────
    private void handleChangePassword() {
        String oldP  = new String(oldPassField.getPassword());
        String newP  = new String(newPassField.getPassword());
        String confP = new String(confPassField.getPassword());

        if (oldP.isEmpty() || newP.isEmpty() || confP.isEmpty()) {
            showMsg("All fields are required.", false); return;
        }
        if (newP.length() < 4) {
            showMsg("New password must be at least 4 characters.", false); return;
        }
        if (!newP.equals(confP)) {
            showMsg("New passwords do not match.", false); return;
        }

        // Verify old password in DB
        String sql = "SELECT 1 FROM users WHERE username=? AND password=? LIMIT 1";
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, Session.currentUser);
            ps.setString(2, oldP);
            if (!ps.executeQuery().next()) {
                showMsg("Current password is incorrect.", false); return;
            }
        } catch (SQLException ex) { ex.printStackTrace(); showMsg("DB error — try again.", false); return; }

        // Update password
        String upd = "UPDATE users SET password=? WHERE username=?";
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(upd)) {
            ps.setString(1, newP);
            ps.setString(2, Session.currentUser);
            ps.executeUpdate();
            oldPassField.setText(""); newPassField.setText(""); confPassField.setText("");
            showMsg("Password updated successfully!", true);
        } catch (SQLException ex) { ex.printStackTrace(); showMsg("DB error — try again.", false); }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void addInfoRow(JPanel card, String key, String val) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new MatteBorder(0,0,1,0,BORDER));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JLabel k = new JLabel(key); k.setFont(new Font("Segoe UI",Font.PLAIN,12)); k.setForeground(TEXT_SEC);
        JLabel v = new JLabel(val); v.setFont(new Font("Segoe UI",Font.BOLD,13));
        v.setForeground("Active".equals(val) ? new Color(100,200,100) :
                        "Administrator".equals(val) ? ACCENT : TEXT_PRI);
        v.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(k, BorderLayout.WEST); row.add(v, BorderLayout.EAST);
        card.add(row); card.add(Box.createVerticalStrut(4));
    }

    private void showMsg(String msg, boolean ok) {
        msgLabel.setText(msg);
        msgLabel.setForeground(ok ? OK_FG : ERROR_FG);
        msgLabel.setBackground(ok ? OK_BG : ERROR_BG);
        msgLabel.setVisible(true); revalidate(); repaint();
    }

    private int fetchAttemptCount() {
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT COUNT(*) FROM login_attempts WHERE username=?")) {
            ps.setString(1, Session.currentUser);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}