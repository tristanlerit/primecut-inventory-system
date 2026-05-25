import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/**
 * ReceiptHistoryPanel — shows all past orders for the current user.
 * Admins see every order. Customers see only their own.
 * Clicking a row expands inline to show the line items.
 */
public class ReceiptHistoryPanel extends JPanel {

    static final Color SURFACE  = new Color(26, 20, 16);
    static final Color BORDER   = new Color(50, 38, 30);
    static final Color ACCENT   = new Color(184, 115, 51);
    static final Color TEXT_PRI = new Color(232, 221, 212);
    static final Color TEXT_SEC = new Color(120, 100, 88);
    static final Color ROW_ALT  = new Color(22, 17, 13);
    static final Color EXPAND_BG = new Color(18, 13, 9);

    private DefaultTableModel model;
    private JTable table;
    private JPanel detailPanel;
    private JLabel detailTitle;
    private JTextArea detailArea;
    private final List<OrderRow> orders = new ArrayList<>();

    // ── Data model ─────────────────────────────────────────────────────────────
    static class OrderRow {
        int    orderId;
        String username;
        String orderedAt;
        double grandTotal;

        OrderRow(int id, String user, String at, double total) {
            orderId = id; username = user; orderedAt = at; grandTotal = total;
        }
    }

    static class LineItem {
        String productName;
        int    pricePerKg;
        double qtyKg;
        double subtotal;

        LineItem(String name, int price, double qty, double sub) {
            productName = name; pricePerKg = price; qtyKg = qty; subtotal = sub;
        }
    }

    // ── Constructor ────────────────────────────────────────────────────────────
    public ReceiptHistoryPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Receipt History");
        title.setFont(new Font("Georgia", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel(Session.isAdmin()
            ? "All customer orders — click a row to view items."
            : "Your past orders — click a row to view the full receipt.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(TEXT_SEC);
        titleBlock.add(title);
        titleBlock.add(sub);

        Login.RoundButton refreshBtn = new Login.RoundButton("⟳ Refresh", new Color(40, 34, 28), new Color(60, 48, 36), 8);
        refreshBtn.setPreferredSize(new Dimension(110, 36));
        header.add(titleBlock, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── KPI strip ─────────────────────────────────────────────────────────
        JPanel kpiStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kpiStrip.setOpaque(false);
        kpiStrip.setBorder(new EmptyBorder(0, 0, 14, 0));
        JLabel[] kpiVals = new JLabel[3];
        String[] kpiKeys = {"TOTAL ORDERS", "TOTAL REVENUE", "AVG ORDER VALUE"};
        for (int i = 0; i < 3; i++) {
            JPanel chip = new JPanel();
            chip.setBackground(new Color(22, 17, 13));
            chip.setLayout(new BoxLayout(chip, BoxLayout.Y_AXIS));
            chip.setBorder(BorderFactory.createCompoundBorder(
                new Login.RoundBorder(BORDER, 6),
                new EmptyBorder(8, 14, 8, 14)
            ));
            JLabel k = new JLabel(kpiKeys[i]);
            k.setFont(new Font("Georgia", Font.PLAIN, 9));
            k.setForeground(TEXT_SEC);
            kpiVals[i] = new JLabel("—");
            kpiVals[i].setFont(new Font("Consolas", Font.BOLD, 18));
            kpiVals[i].setForeground(ACCENT);
            chip.add(k);
            chip.add(kpiVals[i]);
            kpiStrip.add(chip);
        }

        // ── Table ─────────────────────────────────────────────────────────────
        String[] cols = Session.isAdmin()
            ? new String[]{"#", "Customer", "Date & Time", "Total", "Items", ""}
            : new String[]{"#", "Date & Time", "Total", "Items", ""};

        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(isRowSelected(row)
                    ? new Color(184, 115, 51, 50)
                    : (row % 2 == 0 ? SURFACE : ROW_ALT));
                c.setForeground(TEXT_PRI);
                if (c instanceof JComponent) ((JComponent) c).setBorder(new EmptyBorder(10, 14, 10, 14));
                return c;
            }
        };
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(46);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 2));
        table.setBackground(SURFACE);
        table.setForeground(TEXT_PRI);
        table.setSelectionBackground(new Color(184, 115, 51, 50));
        table.setSelectionForeground(TEXT_PRI);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader th = table.getTableHeader();
        th.setBackground(new Color(14, 11, 9));
        th.setForeground(ACCENT);
        th.setFont(new Font("Georgia", Font.BOLD, 11));
        th.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
        th.setReorderingAllowed(false);

        // Total column — amber coloured
        int totalCol = Session.isAdmin() ? 3 : 2;
        table.getColumnModel().getColumn(totalCol).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                lbl.setForeground(ACCENT);
                lbl.setFont(new Font("Consolas", Font.BOLD, 14));
                lbl.setBackground(isRowSelected(row) ? new Color(184,115,51,50) : (row % 2 == 0 ? SURFACE : ROW_ALT));
                lbl.setBorder(new EmptyBorder(10, 14, 10, 14));
                return lbl;
            }
        });

        // View receipt arrow column
        int arrowCol = Session.isAdmin() ? 5 : 4;
        table.getColumnModel().getColumn(arrowCol).setMaxWidth(60);
        table.getColumnModel().getColumn(arrowCol).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel("▼ View");
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lbl.setForeground(new Color(184, 115, 51, 200));
                lbl.setOpaque(true);
                lbl.setBackground(row % 2 == 0 ? SURFACE : ROW_ALT);
                lbl.setBorder(new EmptyBorder(10, 8, 10, 8));
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new Login.RoundBorder(BORDER, 8));
        scroll.getViewport().setBackground(SURFACE);

        // ── Detail panel (receipt preview below table) ─────────────────────────
        detailPanel = new JPanel(new BorderLayout(0, 8));
        detailPanel.setBackground(EXPAND_BG);
        detailPanel.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, BORDER),
            new EmptyBorder(14, 18, 14, 18)
        ));
        detailPanel.setVisible(false);

        detailTitle = new JLabel("Receipt");
        detailTitle.setFont(new Font("Georgia", Font.BOLD, 14));
        detailTitle.setForeground(Color.WHITE);

        JPanel detailTop = new JPanel(new BorderLayout());
        detailTop.setOpaque(false);
        JButton closeDetail = new JButton("✕ Close");
        closeDetail.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        closeDetail.setForeground(TEXT_SEC);
        closeDetail.setBackground(EXPAND_BG);
        closeDetail.setBorder(new EmptyBorder(2, 8, 2, 4));
        closeDetail.setContentAreaFilled(false);
        closeDetail.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeDetail.addActionListener(e -> {
            detailPanel.setVisible(false);
            table.clearSelection();
        });
        detailTop.add(detailTitle, BorderLayout.WEST);
        detailTop.add(closeDetail, BorderLayout.EAST);

        detailArea = new JTextArea(6, 40);
        detailArea.setEditable(false);
        detailArea.setBackground(new Color(14, 10, 7));
        detailArea.setForeground(TEXT_PRI);
        detailArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        detailArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane detailScroll = new JScrollPane(detailArea);
        detailScroll.setBorder(new Login.RoundBorder(BORDER, 6));
        detailScroll.getViewport().setBackground(new Color(14, 10, 7));
        detailScroll.setPreferredSize(new Dimension(0, 160));

        detailPanel.add(detailTop, BorderLayout.NORTH);
        detailPanel.add(detailScroll, BorderLayout.CENTER);

        // ── Layout assembly ────────────────────────────────────────────────────
        JPanel centerArea = new JPanel(new BorderLayout(0, 0));
        centerArea.setOpaque(false);
        centerArea.add(kpiStrip, BorderLayout.NORTH);
        centerArea.add(scroll, BorderLayout.CENTER);
        centerArea.add(detailPanel, BorderLayout.SOUTH);
        add(centerArea, BorderLayout.CENTER);

        // ── Load data ─────────────────────────────────────────────────────────
        loadOrders(kpiVals);

        refreshBtn.addActionListener(e -> loadOrders(kpiVals));

        // Row click → expand detail
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < orders.size()) {
                    expandReceipt(orders.get(row));
                }
            }
        });
    }

    protected boolean isRowSelected(int row) {
		// TODO Auto-generated method stub
		return false;
	}

	// ── Load orders from DB ────────────────────────────────────────────────────
    private void loadOrders(JLabel[] kpiVals) {
        orders.clear();
        model.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy  hh:mm a");

        String sql = Session.isAdmin()
            ? "SELECT o.id, u.username, o.ordered_at, o.grand_total, " +
              "(SELECT COUNT(*) FROM order_items oi WHERE oi.order_id = o.id) AS item_count " +
              "FROM orders o JOIN users u ON o.user_id = u.id ORDER BY o.ordered_at DESC"
            : "SELECT o.id, u.username, o.ordered_at, o.grand_total, " +
              "(SELECT COUNT(*) FROM order_items oi WHERE oi.order_id = o.id) AS item_count " +
              "FROM orders o JOIN users u ON o.user_id = u.id WHERE u.username = ? ORDER BY o.ordered_at DESC";

        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (!Session.isAdmin()) ps.setString(1, Session.currentUser);
            ResultSet rs = ps.executeQuery();

            double revenue = 0;
            int count = 0;
            while (rs.next()) {
                int    id    = rs.getInt("id");
                String user  = rs.getString("username");
                String at    = sdf.format(rs.getTimestamp("ordered_at"));
                double total = rs.getDouble("grand_total");
                int    items = rs.getInt("item_count");

                orders.add(new OrderRow(id, user, at, total));
                revenue += total;
                count++;

                if (Session.isAdmin()) {
                    model.addRow(new Object[]{
                        "#" + id, user, at,
                        String.format("₱%,.2f", total),
                        items + (items == 1 ? " item" : " items"),
                        "▼"
                    });
                } else {
                    model.addRow(new Object[]{
                        "#" + id, at,
                        String.format("₱%,.2f", total),
                        items + (items == 1 ? " item" : " items"),
                        "▼"
                    });
                }
            }

            if (kpiVals != null) {
                kpiVals[0].setText(String.valueOf(count));
                kpiVals[1].setText(count > 0 ? String.format("₱%,.0f", revenue) : "₱0");
                kpiVals[2].setText(count > 0 ? String.format("₱%,.0f", revenue / count) : "₱0");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            model.addRow(new Object[]{"Error loading orders — check DB connection", "", "", "", ""});
        }
    }

    // ── Expand receipt detail ─────────────────────────────────────────────────
    private void expandReceipt(OrderRow order) {
        List<LineItem> items = fetchLineItems(order.orderId);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  %-3s %-18s %8s  %8s  %12s%n",
            "#", "Product", "Qty (kg)", "₱/kg", "Subtotal"));
        sb.append("  " + "─".repeat(58) + "\n");

        int num = 1;
        for (LineItem li : items) {
            sb.append(String.format("  %-3d %-18s %8.2f  %8s  %12s%n",
                num++,
                li.productName.length() > 18 ? li.productName.substring(0, 16) + ".." : li.productName,
                li.qtyKg,
                "₱" + li.pricePerKg,
                String.format("₱%,.2f", li.subtotal)
            ));
        }
        sb.append("  " + "─".repeat(58) + "\n");
        sb.append(String.format("  %-32s  %24s%n",
            "GRAND TOTAL",
            String.format("₱%,.2f", order.grandTotal)));
        sb.append("\n  Ordered at: ").append(order.orderedAt);
        if (Session.isAdmin()) sb.append("  |  Customer: ").append(order.username);

        detailTitle.setText("Receipt — Order #" + order.orderId);
        detailArea.setText(sb.toString());
        detailArea.setCaretPosition(0);
        detailPanel.setVisible(true);
        revalidate(); repaint();
    }

    // ── Fetch line items for an order ─────────────────────────────────────────
    private List<LineItem> fetchLineItems(int orderId) {
        List<LineItem> items = new ArrayList<>();
        String sql = "SELECT product_name, price_per_kg, qty_kg, subtotal " +
                     "FROM order_items WHERE order_id = ? ORDER BY id";
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(new LineItem(
                    rs.getString("product_name"),
                    rs.getInt("price_per_kg"),
                    rs.getDouble("qty_kg"),
                    rs.getDouble("subtotal")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
}