import java.awt.*;
import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;

/**
 * ReportsPanel — fully connected to primecut_db via DBConnector.
 *
 * Live data pulled from:
 *   orders       → total revenue, order count, average order value
 *   order_items  → qty sold per product, revenue per product
 *   products     → product names / emoji
 *
 * Features:
 *  ✔ KPI cards (Total Revenue, Orders Today, Avg Order, Top Item) — real DB data
 *  ✔ Sales-by-item table — aggregated from order_items
 *  ✔ Date-range filter (Today / This Week / This Month / All Time)
 *  ✔ Export CSV — writes the visible table to a file
 *  ✔ Refresh button
 */
public class ReportsPanel extends JPanel {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final Color SURFACE  = new Color(26, 20, 16);
    private static final Color BORDER   = new Color(50, 38, 30);
    private static final Color ACCENT   = new Color(184, 115, 51);
    private static final Color TEXT_PRI = new Color(232, 221, 212);
    private static final Color TEXT_SEC = new Color(120, 100, 88);
    private static final Color ROW_ALT  = new Color(22, 17, 13);

    // ── KPI value labels (updated from DB) ────────────────────────────────────
    private JLabel kpiRevVal, kpiOrdVal, kpiAvgVal, kpiTopVal, kpiTopHint;

    // ── Sales table ───────────────────────────────────────────────────────────
    private javax.swing.table.DefaultTableModel salesModel;

    // ── Filter combo ──────────────────────────────────────────────────────────
    private JComboBox<String> filterCombo;

    // ── Constructor ───────────────────────────────────────────────────────────
    public ReportsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);

        loadData();   // initial load
    }

    // =========================================================================
    //  UI BUILDERS
    // =========================================================================

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));

        // Title block
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Sales Reports");
        title.setFont(new Font("Georgia", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Live summary from primecut_db — " +
            new SimpleDateFormat("MMMM yyyy").format(new Date()));
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(TEXT_SEC);
        titleBlock.add(title);
        titleBlock.add(sub);

        // Right controls
        filterCombo = new JComboBox<>(new String[]{"Today", "This Week", "This Month", "All Time"});
        filterCombo.setBackground(new Color(30, 24, 18));
        filterCombo.setForeground(TEXT_PRI);
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterCombo.setPreferredSize(new Dimension(130, 34));
        filterCombo.addActionListener(e -> loadData());

        Login.RoundButton refreshBtn = roundBtn("↺ Refresh", new Color(40, 35, 30), new Color(55, 45, 35));
        Login.RoundButton exportBtn  = roundBtn("Export CSV", ACCENT, new Color(140, 80, 20));
        refreshBtn.addActionListener(e -> loadData());
        exportBtn.addActionListener(e  -> exportCSV());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(filterCombo);
        controls.add(refreshBtn);
        controls.add(exportBtn);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(controls,   BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        // ── KPI cards ─────────────────────────────────────────────────────────
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.setBorder(new EmptyBorder(0, 0, 18, 0));

        // Card 1 — Total Revenue
        kpiRevVal  = kpiVal("₱—");
        kpiRow.add(kpiCard("TOTAL REVENUE",  kpiRevVal, new JLabel("+loading...", SwingConstants.LEFT)));

        // Card 2 — Orders
        kpiOrdVal  = kpiVal("—");
        kpiRow.add(kpiCard("TOTAL ORDERS",   kpiOrdVal, new JLabel("in selected period", SwingConstants.LEFT)));

        // Card 3 — Avg Order
        kpiAvgVal  = kpiVal("₱—");
        kpiRow.add(kpiCard("AVG ORDER VALUE", kpiAvgVal, new JLabel("per transaction", SwingConstants.LEFT)));

        // Card 4 — Top Item
        kpiTopVal  = kpiVal("—");
        kpiTopHint = new JLabel("loading...", SwingConstants.LEFT);
        kpiTopHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        kpiTopHint.setForeground(TEXT_SEC);
        kpiRow.add(kpiCard("TOP ITEM", kpiTopVal, kpiTopHint));

        // ── Sales table ───────────────────────────────────────────────────────
        String[] cols = {"Item", "Qty Sold (kg)", "Revenue", "Avg Price", "Share %"};
        salesModel = new javax.swing.table.DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(salesModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(42);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 2));
        table.setBackground(SURFACE);
        table.setForeground(TEXT_PRI);
        table.setSelectionBackground(new Color(184, 115, 51, 60));
        table.setSelectionForeground(TEXT_PRI);
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                lbl.setBackground(row % 2 == 0 ? SURFACE : ROW_ALT);
                lbl.setForeground(col == 2 ? ACCENT : TEXT_PRI);   // Revenue column amber
                lbl.setBorder(new EmptyBorder(10, 12, 10, 12));
                if (col == 2) lbl.setFont(new Font("Consolas", Font.BOLD, 13));
                return lbl;
            }
        });

        javax.swing.table.JTableHeader th = table.getTableHeader();
        th.setBackground(new Color(14, 11, 9));
        th.setForeground(ACCENT);
        th.setFont(new Font("Georgia", Font.BOLD, 11));
        th.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
        th.setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new Login.RoundBorder(BORDER, 8));
        scroll.getViewport().setBackground(SURFACE);

        // ── Assemble ──────────────────────────────────────────────────────────
        JPanel center = new JPanel(new BorderLayout(0, 0));
        center.setOpaque(false);
        center.add(kpiRow, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        return center;
    }

    // =========================================================================
    //  DATABASE  —  LOAD
    // =========================================================================

    private void loadData() {
        String dateFilter = buildDateFilter();

        SwingWorker<Void, Void> worker = new SwingWorker<>() {

            // ── DB results ────────────────────────────────────────────────────
            double  totalRevenue = 0;
            int     totalOrders  = 0;
            double  avgOrder     = 0;
            String  topItem      = "—";
            String  topHint      = "";
            Object[][] salesRows = new Object[0][];

            @Override
            protected Void doInBackground() {
                try (Connection con = DBConnector.getConnection()) {

                    // ── KPI 1-3: revenue, orders, avg ─────────────────────────
                    String kpiSql = "SELECT COUNT(*) AS cnt, " +
                                    "COALESCE(SUM(grand_total),0) AS rev, " +
                                    "COALESCE(AVG(grand_total),0) AS avg_v " +
                                    "FROM orders" + dateFilter;

                    try (PreparedStatement ps = con.prepareStatement(kpiSql);
                         ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            totalOrders  = rs.getInt("cnt");
                            totalRevenue = rs.getDouble("rev");
                            avgOrder     = rs.getDouble("avg_v");
                        }
                    }

                    // ── Sales by item ──────────────────────────────────────────
                    String itemSql =
                        "SELECT oi.product_name, " +
                        "       COALESCE(p.emoji, '🥩') AS emoji, " +
                        "       SUM(oi.qty_kg)   AS total_qty, " +
                        "       SUM(oi.subtotal)  AS total_rev, " +
                        "       AVG(oi.price_per_kg) AS avg_price " +
                        "FROM order_items oi " +
                        "LEFT JOIN products p ON LOWER(p.name) = LOWER(oi.product_name) " +
                        (dateFilter.isEmpty()
                            ? ""
                            : "JOIN orders o ON oi.order_id = o.id " +
                              "WHERE o.ordered_at >= " + dateClause()) +
                        " GROUP BY oi.product_name, p.emoji " +
                        "ORDER BY total_rev DESC";

                    try (PreparedStatement ps = con.prepareStatement(itemSql);
                         ResultSet rs = ps.executeQuery()) {

                        java.util.List<Object[]> rows = new java.util.ArrayList<>();
                        double grandRev = totalRevenue > 0 ? totalRevenue : 1;

                        while (rs.next()) {
                            String name  = rs.getString("product_name");
                            String emoji = rs.getString("emoji");
                            double qty   = rs.getDouble("total_qty");
                            double rev   = rs.getDouble("total_rev");
                            double avg   = rs.getDouble("avg_price");
                            int    share = (int) Math.round(rev / grandRev * 100);

                            rows.add(new Object[]{
                                emoji + " " + name,
                                String.format("%.2f kg", qty),
                                "₱" + String.format("%,.2f", rev),
                                "₱" + String.format("%,.0f/kg", avg),
                                share + "%"
                            });
                        }
                        salesRows = rows.toArray(new Object[0][]);

                        if (salesRows.length > 0) {
                            topItem = salesRows[0][0].toString();
                            topHint = salesRows[0][2] + " · " + salesRows[0][1];
                        }
                    }

                } catch (SQLException e) {
                    e.printStackTrace();
                }
                return null;
            }

            @Override
            protected void done() {
                // Update KPI labels
                kpiRevVal.setText("₱" + String.format("%,.0f", totalRevenue));
                kpiOrdVal.setText(String.valueOf(totalOrders));
                kpiAvgVal.setText("₱" + String.format("%,.0f", avgOrder));
                kpiTopVal.setText(topItem);
                kpiTopHint.setText(topHint);

                // Rebuild sales table
                salesModel.setRowCount(0);
                for (Object[] row : salesRows) salesModel.addRow(row);

                revalidate(); repaint();
            }
        };
        worker.execute();
    }

    // =========================================================================
    //  EXPORT CSV
    // =========================================================================

    private void exportCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("sales_report_" +
            new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date()) + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            // Header row
            for (int c = 0; c < salesModel.getColumnCount(); c++) {
                pw.print(salesModel.getColumnName(c));
                if (c < salesModel.getColumnCount() - 1) pw.print(",");
            }
            pw.println();
            // Data rows
            for (int r = 0; r < salesModel.getRowCount(); r++) {
                for (int c = 0; c < salesModel.getColumnCount(); c++) {
                    Object val = salesModel.getValueAt(r, c);
                    String cell = val != null ? val.toString().replace(",", "") : "";
                    pw.print(cell);
                    if (c < salesModel.getColumnCount() - 1) pw.print(",");
                }
                pw.println();
            }
            JOptionPane.showMessageDialog(this,
                "CSV exported to:\n" + file.getAbsolutePath(),
                "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Export failed:\n" + e.getMessage(),
                "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    //  HELPERS
    // =========================================================================

    /** Returns a WHERE / empty string based on the selected filter. */
    private String buildDateFilter() {
        switch ((String) filterCombo.getSelectedItem()) {
            case "Today":      return " WHERE DATE(ordered_at) = CURDATE()";
            case "This Week":  return " WHERE YEARWEEK(ordered_at,1) = YEARWEEK(CURDATE(),1)";
            case "This Month": return " WHERE YEAR(ordered_at)=YEAR(CURDATE()) AND MONTH(ordered_at)=MONTH(CURDATE())";
            default:           return "";   // All Time
        }
    }

    /** Returns just the CURDATE clause used in the item sub-query. */
    private String dateClause() {
        switch ((String) filterCombo.getSelectedItem()) {
            case "Today":      return "CURDATE()";
            case "This Week":  return "DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY)";
            case "This Month": return "DATE_FORMAT(CURDATE(),'%Y-%m-01')";
            default:           return "'1970-01-01'";
        }
    }

    // ── UI factory helpers ────────────────────────────────────────────────────

    private JLabel kpiVal(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Consolas", Font.BOLD, 22));
        lbl.setForeground(ACCENT);
        return lbl;
    }

    private JPanel kpiCard(String keyText, JLabel valLabel, JLabel hintLabel) {
        JPanel card = new JPanel();
        card.setBackground(new Color(22, 17, 13));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            new Login.RoundBorder(BORDER, 8),
            new EmptyBorder(16, 16, 16, 16)
        ));
        JLabel key = new JLabel(keyText.toUpperCase());
        key.setFont(new Font("Georgia", Font.PLAIN, 9));
        key.setForeground(TEXT_SEC);
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hintLabel.setForeground(TEXT_SEC);
        card.add(key);
        card.add(Box.createVerticalStrut(6));
	        card.add(valLabel);
	        card.add(Box.createVerticalStrut(4));
        card.add(hintLabel);
        return card;
    }

    private Login.RoundButton roundBtn(String label, Color bg, Color hover) {
        Login.RoundButton btn = new Login.RoundButton(label, bg, hover, 8);
        btn.setPreferredSize(new Dimension(120, 34));
        return btn;
    }
}