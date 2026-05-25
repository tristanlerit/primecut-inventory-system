import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

public class OrdersPanel extends JPanel {

    private JCheckBox[]  checkBoxes;
    private JTextField[] qtyFields;
    private JTextArea    receipt;
    private JLabel       totalLabel;

    public OrdersPanel() {
        final Color BG       = new Color(18, 14, 12);
        final Color SURFACE  = new Color(26, 20, 16);
        final Color BORDER   = new Color(50, 38, 30);
        final Color ACCENT   = new Color(184, 115, 51);
        final Color TEXT_PRI = new Color(232, 221, 212);
        final Color TEXT_SEC = new Color(120, 100, 88);
        final Font MONO_FONT = new Font("Consolas", Font.BOLD, 13);

        setOpaque(false);
        setLayout(new GridLayout(1, 2, 20, 0));
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Pull live products from DB
        List<ProductRegistry.Product> products = ProductRegistry.getProducts();
        int count = products.size();
        checkBoxes = new JCheckBox[count];
        qtyFields  = new JTextField[count];

        // ── Left: Order card ─────────────────────────────────────────────────
        Login.CardPanel orderCard = new Login.CardPanel();
        orderCard.setLayout(new BoxLayout(orderCard, BoxLayout.Y_AXIS));

        JLabel orderTitle = new JLabel("Today's Menu");
        orderTitle.setFont(new Font("Georgia", Font.BOLD, 20)); orderTitle.setForeground(Color.WHITE);
        JLabel orderSub = new JLabel("Select items and enter quantity in kg.");
        orderSub.setFont(new Font("Segoe UI", Font.PLAIN, 12)); orderSub.setForeground(TEXT_SEC);
        orderCard.add(orderTitle); orderCard.add(Box.createVerticalStrut(4)); orderCard.add(orderSub);
        orderCard.add(Box.createVerticalStrut(16));

        for (int i = 0; i < count; i++) {
            final int idx = i;
            ProductRegistry.Product p = products.get(i);

            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setOpaque(false);
            row.setBorder(new MatteBorder(0, 0, 1, 0, new Color(35, 27, 22)));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

            JPanel itemLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            itemLeft.setOpaque(false);
            checkBoxes[i] = new JCheckBox();
            checkBoxes[i].setOpaque(false);

            JLabel name  = new JLabel(p.emoji + "  " + p.name);
            name.setFont(new Font("Segoe UI", Font.BOLD, 14)); name.setForeground(TEXT_PRI);
            JLabel price = new JLabel("₱" + p.pricePerKg + "/kg");
            price.setFont(new Font("Consolas", Font.PLAIN, 12)); price.setForeground(ACCENT);

            // Stock warning label
            JLabel stockLbl = new JLabel(p.status());
            stockLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            switch (p.status()) {
                case "In Stock":     stockLbl.setForeground(new Color(100, 200, 100)); break;
                case "Low Stock":    stockLbl.setForeground(new Color(220, 180, 60));  break;
                case "Out of Stock": stockLbl.setForeground(new Color(220, 80, 60));   break;
            }

            JPanel nameBlock = new JPanel();
            nameBlock.setOpaque(false);
            nameBlock.setLayout(new BoxLayout(nameBlock, BoxLayout.Y_AXIS));
            nameBlock.add(name); nameBlock.add(price); nameBlock.add(stockLbl);
            itemLeft.add(checkBoxes[i]); itemLeft.add(nameBlock);

            qtyFields[i] = new JTextField("0", 5);
            qtyFields[i].setBackground(new Color(22, 18, 14));
            qtyFields[i].setForeground(TEXT_PRI); qtyFields[i].setCaretColor(ACCENT);
            qtyFields[i].setFont(MONO_FONT); qtyFields[i].setHorizontalAlignment(JTextField.CENTER);
            qtyFields[i].setBorder(BorderFactory.createCompoundBorder(
                new Login.RoundBorder(BORDER, 5), new EmptyBorder(5, 8, 5, 8)));
            qtyFields[i].setPreferredSize(new Dimension(70, 32));

            // Disable field if out of stock
            if (!p.isAvailable()) {
                qtyFields[i].setEnabled(false);
                checkBoxes[i].setEnabled(false);
            }

            qtyFields[i].addFocusListener(new java.awt.event.FocusAdapter() {
                public void focusGained(java.awt.event.FocusEvent e) {
                    if (qtyFields[idx].isEnabled()) checkBoxes[idx].setSelected(true);
                }
            });

            JLabel kgLabel = new JLabel("kg");
            kgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11)); kgLabel.setForeground(TEXT_SEC);
            JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            rightPanel.setOpaque(false);
            rightPanel.add(qtyFields[i]); rightPanel.add(kgLabel);

            row.add(itemLeft, BorderLayout.WEST);
            row.add(rightPanel, BorderLayout.EAST);
            orderCard.add(row); orderCard.add(Box.createVerticalStrut(4));
        }

        orderCard.add(Box.createVerticalStrut(16));
        Login.RoundButton orderBtn = new Login.RoundButton("Place Order", ACCENT, new Color(140, 80, 20), 8);
        orderBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        orderBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        orderCard.add(orderBtn);
        add(orderCard);

        // ── Right: Receipt + Stats ────────────────────────────────────────────
        JPanel rightCol = new JPanel();
        rightCol.setOpaque(false);
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));

        Login.CardPanel receiptCard = new Login.CardPanel();
        receiptCard.setLayout(new BoxLayout(receiptCard, BoxLayout.Y_AXIS));
        JLabel recTitle = new JLabel("Order Receipt");
        recTitle.setFont(new Font("Georgia", Font.BOLD, 20)); recTitle.setForeground(Color.WHITE);
        receiptCard.add(recTitle); receiptCard.add(Box.createVerticalStrut(14));

        receipt = new JTextArea("No items selected.");
        receipt.setEditable(false); receipt.setBackground(new Color(20, 16, 12));
        receipt.setForeground(TEXT_PRI); receipt.setFont(MONO_FONT);
        receipt.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane scrollPane = new JScrollPane(receipt);
        scrollPane.setPreferredSize(new Dimension(0, 160));
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        scrollPane.setBorder(new Login.RoundBorder(BORDER, 5));
        scrollPane.getViewport().setBackground(new Color(20, 16, 12));
        receiptCard.add(scrollPane); receiptCard.add(Box.createVerticalStrut(14));

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER); sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        receiptCard.add(sep); receiptCard.add(Box.createVerticalStrut(10));

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        JLabel totalKey = new JLabel("TOTAL");
        totalKey.setFont(new Font("Georgia", Font.BOLD, 14)); totalKey.setForeground(TEXT_SEC);
        totalLabel = new JLabel("₱0.00");
        totalLabel.setFont(new Font("Consolas", Font.BOLD, 26)); totalLabel.setForeground(ACCENT);
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalRow.add(totalKey, BorderLayout.WEST); totalRow.add(totalLabel, BorderLayout.EAST);
        receiptCard.add(totalRow);

        rightCol.add(receiptCard); rightCol.add(Box.createVerticalStrut(16));

        // Stats card
        Login.CardPanel statsCard = new Login.CardPanel();
        statsCard.setLayout(new GridLayout(2, 2, 12, 10));
        JLabel[] statValues = new JLabel[4];
        String[][] statDefs = {
            {"Signed In As", Session.currentUser != null ? Session.currentUser : "—"},
            {"Status",       "Active"},
            {"Items",        "0 selected"},
            {"Est. Total",   "₱0.00"},
        };
        for (int i = 0; i < statDefs.length; i++) {
            JPanel cell = new JPanel();
            cell.setBackground(new Color(20, 16, 12));
            cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
            cell.setBorder(BorderFactory.createCompoundBorder(
                new Login.RoundBorder(BORDER, 5), new EmptyBorder(10, 12, 10, 12)));
            JLabel key = new JLabel(statDefs[i][0].toUpperCase());
            key.setFont(new Font("Georgia", Font.PLAIN, 9)); key.setForeground(TEXT_SEC);
            statValues[i] = new JLabel(statDefs[i][1]);
            statValues[i].setFont(new Font("Segoe UI", Font.BOLD, 14)); statValues[i].setForeground(TEXT_PRI);
            if (statDefs[i][0].equals("Status")) statValues[i].setForeground(new Color(100, 200, 100));
            cell.add(key); cell.add(Box.createVerticalStrut(4)); cell.add(statValues[i]);
            statsCard.add(cell);
        }
        rightCol.add(statsCard);
        add(rightCol);

        // ── Place Order action ────────────────────────────────────────────────
        orderBtn.addActionListener(e -> {
            List<ProductRegistry.Product> prods = ProductRegistry.getProducts();
            double total = 0;
            int itemCount = 0;
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-3s %-10s %6s  %10s%n", "#", "Item", "Qty", "Subtotal"));
            sb.append("─".repeat(36)).append("\n");

            // Validate quantities before saving
            double[] qtys = new double[prods.size()];
            for (int i = 0; i < prods.size(); i++) {
                if (checkBoxes[i].isSelected()) {
                    try {
                        double qty = Double.parseDouble(qtyFields[i].getText());
                        if (qty <= 0) { checkBoxes[i].setSelected(false); continue; }
                        if (qty > prods.get(i).stockKg) {
                            JOptionPane.showMessageDialog(this,
                                "Not enough stock for " + prods.get(i).name +
                                ". Available: " + prods.get(i).stockKg + " kg",
                                "Insufficient Stock", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        qtys[i] = qty;
                    } catch (NumberFormatException ex) {
                        qtys[i] = 0; checkBoxes[i].setSelected(false);
                    }
                }
            }

            // Build receipt lines
            for (int i = 0; i < prods.size(); i++) {
                if (checkBoxes[i].isSelected() && qtys[i] > 0) {
                    ProductRegistry.Product p = prods.get(i);
                    double cost = qtys[i] * p.pricePerKg;
                    total += cost; itemCount++;
                    sb.append(String.format("%-3s %-10s %5.1fkg  ₱%,8.2f%n",
                        p.emoji, p.name, qtys[i], cost));
                }
            }

            if (itemCount == 0) {
                receipt.setText("No items selected."); totalLabel.setText("₱0.00");
                statValues[2].setText("0 selected"); statValues[3].setText("₱0.00");
                return;
            }

            sb.append("─".repeat(36)).append("\n");
            sb.append(String.format("%-20s  ₱%,8.2f%n", "GRAND TOTAL", total));
            sb.append("\nOrdered: ").append(new SimpleDateFormat("MMM d, yyyy hh:mm a").format(new Date()));

            // ── Save order to DB ──────────────────────────────────────────────
            boolean saved = saveOrderToDB(prods, qtys, total);
            if (!saved) {
                JOptionPane.showMessageDialog(this,
                    "Order could not be saved to database.", "DB Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Deduct stock in DB + registry
            for (int i = 0; i < prods.size(); i++) {
                if (checkBoxes[i].isSelected() && qtys[i] > 0) {
                    double newStock = prods.get(i).stockKg - qtys[i];
                    ProductRegistry.updateStock(
                        ProductRegistry.getProducts().indexOf(prods.get(i)),
                        Math.max(0, newStock)
                    );
                }
            }

            receipt.setText(sb.toString());
            totalLabel.setText(String.format("₱%,.2f", total));
            statValues[2].setText(itemCount + " item" + (itemCount != 1 ? "s" : ""));
            statValues[3].setText(String.format("₱%,.2f", total));

            // Reset selections
            for (JCheckBox cb : checkBoxes) cb.setSelected(false);
            for (JTextField tf : qtyFields) tf.setText("0");
        });
    }

    /**
     * Saves the order header + line items to DB inside a transaction.
     * Returns true on success.
     */
    private boolean saveOrderToDB(List<ProductRegistry.Product> prods, double[] qtys, double grandTotal) {
        Connection con = null;
        try {
            con = DBConnector.getConnection();
            con.setAutoCommit(false);

            // Look up user id
            int userId = -1;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id FROM users WHERE username = ? LIMIT 1")) {
                ps.setString(1, Session.currentUser);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) userId = rs.getInt("id");
            }
            if (userId == -1) throw new SQLException("User not found: " + Session.currentUser);

            // Insert order header
            int orderId;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (user_id, grand_total) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setDouble(2, grandTotal);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (!keys.next()) throw new SQLException("No order id returned");
                orderId = keys.getInt(1);
            }

            // Insert line items
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO order_items (order_id, product_id, product_name, price_per_kg, qty_kg, subtotal) " +
                    "VALUES (?, ?, ?, ?, ?, ?)")) {
                for (int i = 0; i < prods.size(); i++) {
                    if (qtys[i] > 0) {
                        ProductRegistry.Product p = prods.get(i);
                        ps.setInt(1, orderId);
                        ps.setInt(2, p.dbId);
                        ps.setString(3, p.name);
                        ps.setInt(4, p.pricePerKg);
                        ps.setDouble(5, qtys[i]);
                        ps.setDouble(6, qtys[i] * p.pricePerKg);
                        ps.addBatch();
                    }
                }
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
}