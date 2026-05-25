import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class ProductsPanel extends JPanel {

    private DefaultTableModel model;
    private JTable table;

    // Column indices
    private static final int COL_EMOJI  = 0;
    private static final int COL_NAME   = 1;
    private static final int COL_PRICE  = 2;
    private static final int COL_STOCK  = 3;
    private static final int COL_STATUS = 4;
    private static final int COL_EDIT   = 5;

    final Color SURFACE  = new Color(26, 20, 16);
    final Color BORDER   = new Color(50, 38, 30);
    final Color ACCENT   = new Color(184, 115, 51);
    final Color TEXT_PRI = new Color(232, 221, 212);
    final Color TEXT_SEC = new Color(120, 100, 88);
    final Color ROW_ALT  = new Color(22, 17, 13);

    public ProductsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Product Inventory");
        title.setFont(new Font("Georgia", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Double-click a row to edit stock and price. Use the + button to add new products.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(TEXT_SEC);
        titleBlock.add(title);
        titleBlock.add(sub);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        Login.RoundButton refreshBtn = new Login.RoundButton("⟳ Refresh", new Color(40, 34, 28), new Color(60, 48, 36), 8);
        refreshBtn.setPreferredSize(new Dimension(110, 36));
        Login.RoundButton addBtn = new Login.RoundButton("+ Add Product", ACCENT, new Color(140, 80, 20), 8);
        addBtn.setPreferredSize(new Dimension(140, 36));
        btnPanel.add(refreshBtn);
        btnPanel.add(addBtn);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(btnPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Summary strip ────────────────────────────────────────────────────
        JPanel summaryStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        summaryStrip.setOpaque(false);
        summaryStrip.setBorder(new EmptyBorder(0, 0, 12, 0));
        JLabel[] summaryLabels = new JLabel[3];
        for (int i = 0; i < 3; i++) {
            JPanel chip = new JPanel();
            chip.setBackground(new Color(26, 20, 16));
            chip.setLayout(new BoxLayout(chip, BoxLayout.Y_AXIS));
            chip.setBorder(BorderFactory.createCompoundBorder(
                new Login.RoundBorder(BORDER, 6),
                new EmptyBorder(6, 14, 6, 14)
            ));
            String[] keys = {"TOTAL PRODUCTS", "IN STOCK", "LOW / OUT"};
            JLabel k = new JLabel(keys[i]);
            k.setFont(new Font("Georgia", Font.PLAIN, 9));
            k.setForeground(TEXT_SEC);
            summaryLabels[i] = new JLabel("—");
            summaryLabels[i].setFont(new Font("Consolas", Font.BOLD, 18));
            summaryLabels[i].setForeground(ACCENT);
            chip.add(k);
            chip.add(summaryLabels[i]);
            summaryStrip.add(chip);
        }

        // ── Table ─────────────────────────────────────────────────────────────
        String[] cols = {"", "Product", "Price/kg", "Stock (kg)", "Status", "Actions"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        rebuildTable(summaryLabels);

        table = new JTable(model) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(isRowSelected(row)
                    ? new Color(184, 115, 51, 60)
                    : (row % 2 == 0 ? SURFACE : ROW_ALT));
                c.setForeground(TEXT_PRI);
                if (c instanceof JComponent) ((JComponent) c).setBorder(new EmptyBorder(8, 12, 8, 12));
                return c;
            }
        };
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(44);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 2));
        table.setBackground(SURFACE);
        table.setForeground(TEXT_PRI);
        table.setSelectionBackground(new Color(184, 115, 51, 60));
        table.setSelectionForeground(TEXT_PRI);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader th = table.getTableHeader();
        th.setBackground(new Color(14, 11, 9));
        th.setForeground(ACCENT);
        th.setFont(new Font("Georgia", Font.BOLD, 11));
        th.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
        th.setReorderingAllowed(false);

        table.getColumnModel().getColumn(COL_EMOJI).setMaxWidth(42);
        table.getColumnModel().getColumn(COL_NAME).setPreferredWidth(180);
        table.getColumnModel().getColumn(COL_EDIT).setMaxWidth(90);
        table.getColumnModel().getColumn(COL_EDIT).setMinWidth(90);

        // Status colour renderer
        table.getColumnModel().getColumn(COL_STATUS).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String status = val != null ? val.toString() : "";
                lbl.setBackground(row % 2 == 0 ? SURFACE : ROW_ALT);
                lbl.setBorder(new EmptyBorder(8, 12, 8, 12));
                switch (status) {
                    case "In Stock":     lbl.setForeground(new Color(100, 200, 100)); break;
                    case "Low Stock":    lbl.setForeground(new Color(220, 180, 60));  break;
                    case "Out of Stock": lbl.setForeground(new Color(220, 80, 60));   break;
                    default:             lbl.setForeground(TEXT_PRI);
                }
                return lbl;
            }
        });

        // Edit button renderer
        table.getColumnModel().getColumn(COL_EDIT).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel("✎ Edit");
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lbl.setForeground(ACCENT);
                lbl.setOpaque(true);
                lbl.setBackground(row % 2 == 0 ? SURFACE : ROW_ALT);
                lbl.setBorder(new EmptyBorder(8, 12, 8, 12));
                lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new Login.RoundBorder(BORDER, 8));
        scroll.getViewport().setBackground(SURFACE);
        scroll.setBackground(SURFACE);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(summaryStrip, BorderLayout.NORTH);
        centerPanel.add(scroll, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // ── Inline stock edit panel (shown below table on row click) ──────────
        JPanel inlinePanel = buildInlineEditPanel(summaryLabels);
        add(inlinePanel, BorderLayout.SOUTH);

        // ── Events ────────────────────────────────────────────────────────────
        addBtn.addActionListener(e -> showAddProductDialog(summaryLabels));
        refreshBtn.addActionListener(e -> {
            ProductRegistry.refresh();
            rebuildTable(summaryLabels);
            model.fireTableDataChanged();
        });

        // Single click → show inline editor
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < ProductRegistry.getProducts().size()) {
                    showInlineEditor(row, inlinePanel, summaryLabels);
                }
            }
        });

        // Double-click → full edit dialog
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row >= 0) {
                    if (e.getClickCount() == 2 || col == COL_EDIT) {
                        showEditDialog(row, summaryLabels);
                    }
                }
            }
        });

        // Refresh table whenever ProductRegistry changes
        ProductRegistry.addChangeListener(() -> {
            rebuildTable(summaryLabels);
            model.fireTableDataChanged();
        });
    }

    // ── Rebuild table rows ─────────────────────────────────────────────────────
    private void rebuildTable(JLabel[] summaryLabels) {
        model.setRowCount(0);
        int inStock = 0, lowOut = 0;
        for (ProductRegistry.Product p : ProductRegistry.getProducts()) {
            model.addRow(new Object[]{
                p.emoji, p.name, "₱" + p.pricePerKg,
                String.format("%.2f kg", p.stockKg), p.status(), "Edit"
            });
            if ("In Stock".equals(p.status())) inStock++;
            else lowOut++;
        }
        int total = ProductRegistry.getProducts().size();
        if (summaryLabels != null) {
            summaryLabels[0].setText(String.valueOf(total));
            summaryLabels[1].setText(String.valueOf(inStock));
            summaryLabels[2].setText(String.valueOf(lowOut));
        }
    }

    // ── Inline edit panel (bottom strip) ──────────────────────────────────────
    private final JLabel inlineNameLbl  = new JLabel("Select a product row to quick-edit stock");
    private final JTextField inlineStockField = new JTextField(8);
    private final JTextField inlinePriceField = new JTextField(8);
    private final Login.RoundButton inlineSaveBtn =
        new Login.RoundButton("Save", new Color(184, 115, 51), new Color(140, 80, 20), 6);
    private final Login.RoundButton inlineDeleteBtn =
        new Login.RoundButton("Remove", new Color(140, 40, 40), new Color(100, 20, 20), 6);
    private int selectedRow = -1;

    private JPanel buildInlineEditPanel(JLabel[] summaryLabels) {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(new Color(20, 15, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, BORDER),
            new EmptyBorder(12, 16, 12, 16)
        ));

        inlineNameLbl.setFont(new Font("Georgia", Font.BOLD, 13));
        inlineNameLbl.setForeground(new Color(180, 160, 140));

        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        fields.setOpaque(false);

        styleInlineField(inlineStockField);
        styleInlineField(inlinePriceField);
        inlineStockField.setEnabled(false);
        inlinePriceField.setEnabled(false);

        inlineSaveBtn.setPreferredSize(new Dimension(80, 32));
        inlineDeleteBtn.setPreferredSize(new Dimension(90, 32));
        inlineSaveBtn.setEnabled(false);
        inlineDeleteBtn.setEnabled(false);

        fields.add(new JLabel("Stock (kg):") {{ setForeground(new Color(120,100,88)); setFont(new Font("Segoe UI",Font.PLAIN,12)); }});
        fields.add(inlineStockField);
        fields.add(Box.createHorizontalStrut(8));
        fields.add(new JLabel("Price/kg (₱):") {{ setForeground(new Color(120,100,88)); setFont(new Font("Segoe UI",Font.PLAIN,12)); }});
        fields.add(inlinePriceField);
        fields.add(Box.createHorizontalStrut(12));
        fields.add(inlineSaveBtn);
        fields.add(inlineDeleteBtn);

        panel.add(inlineNameLbl, BorderLayout.WEST);
        panel.add(fields, BorderLayout.CENTER);

        inlineSaveBtn.addActionListener(e -> {
            if (selectedRow < 0) return;
            try {
                double newStock = Double.parseDouble(inlineStockField.getText().trim());
                int newPrice    = Integer.parseInt(inlinePriceField.getText().trim());
                if (newStock < 0 || newPrice < 0) throw new NumberFormatException();
                ProductRegistry.updateStock(selectedRow, newStock);
                ProductRegistry.updatePrice(selectedRow, newPrice);
                rebuildTable(summaryLabels);
                model.fireTableDataChanged();
                showToast("✓ Saved: " + ProductRegistry.getProducts().get(selectedRow).name);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Please enter valid numbers (stock ≥ 0, price ≥ 0).",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        inlineDeleteBtn.addActionListener(e -> {
            if (selectedRow < 0) return;
            String name = ProductRegistry.getProducts().get(selectedRow).name;
            int confirm = JOptionPane.showConfirmDialog(this,
                "Remove \"" + name + "\" from inventory?\nThis hides it from the menu (soft delete).",
                "Confirm Remove", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                ProductRegistry.removeProduct(selectedRow);
                selectedRow = -1;
                inlineNameLbl.setText("Select a product row to quick-edit stock");
                inlineStockField.setText(""); inlineStockField.setEnabled(false);
                inlinePriceField.setText(""); inlinePriceField.setEnabled(false);
                inlineSaveBtn.setEnabled(false);
                inlineDeleteBtn.setEnabled(false);
                rebuildTable(summaryLabels);
                model.fireTableDataChanged();
            }
        });

        return panel;
    }

    private void styleInlineField(JTextField f) {
        f.setBackground(new Color(30, 24, 18));
        f.setForeground(new Color(232, 221, 212));
        f.setCaretColor(new Color(184, 115, 51));
        f.setFont(new Font("Consolas", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
            new Login.RoundBorder(BORDER, 4),
            new EmptyBorder(5, 8, 5, 8)
        ));
        f.setPreferredSize(new Dimension(90, 30));
    }

    private void showInlineEditor(int row, JPanel inlinePanel, JLabel[] summaryLabels) {
        selectedRow = row;
        ProductRegistry.Product p = ProductRegistry.getProducts().get(row);
        inlineNameLbl.setText("  " + p.emoji + "  " + p.name);
        inlineStockField.setText(String.format("%.2f", p.stockKg));
        inlinePriceField.setText(String.valueOf(p.pricePerKg));
        inlineStockField.setEnabled(true);
        inlinePriceField.setEnabled(true);
        inlineSaveBtn.setEnabled(true);
        inlineDeleteBtn.setEnabled(true);
        inlineStockField.requestFocusInWindow();
    }

    // ── Full edit dialog (double-click) ────────────────────────────────────────
    private void showEditDialog(int row, JLabel[] summaryLabels) {
        ProductRegistry.Product p = ProductRegistry.getProducts().get(row);
        JTextField stockField = new JTextField(String.format("%.2f", p.stockKg), 10);
        JTextField priceField = new JTextField(String.valueOf(p.pricePerKg), 10);
        JTextField nameField  = new JTextField(p.name, 14);
        JTextField emojiField = new JTextField(p.emoji, 4);

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Emoji:"));        form.add(emojiField);
        form.add(new JLabel("Name:"));         form.add(nameField);
        form.add(new JLabel("Stock (kg):"));   form.add(stockField);
        form.add(new JLabel("Price/kg (₱):")); form.add(priceField);

        int result = JOptionPane.showConfirmDialog(this, form,
            "Edit — " + p.name, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                double newStock = Double.parseDouble(stockField.getText().trim());
                int    newPrice = Integer.parseInt(priceField.getText().trim());
                if (newStock < 0 || newPrice < 0) throw new NumberFormatException();
                ProductRegistry.updateStock(row, Math.max(0, newStock));
                ProductRegistry.updatePrice(row, Math.max(0, newPrice));
                rebuildTable(summaryLabels);
                model.fireTableDataChanged();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Please enter valid numbers.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ── Add product dialog ────────────────────────────────────────────────────
    private void showAddProductDialog(JLabel[] summaryLabels) {
        JTextField nameField  = new JTextField(12);
        JTextField emojiField = new JTextField("🥩", 4);
        JTextField priceField = new JTextField(8);
        JTextField stockField = new JTextField(8);
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Emoji:"));        form.add(emojiField);
        form.add(new JLabel("Name:"));         form.add(nameField);
        form.add(new JLabel("Price/kg (₱):")); form.add(priceField);
        form.add(new JLabel("Stock (kg):"));   form.add(stockField);
        int result = JOptionPane.showConfirmDialog(this, form,
            "Add New Product", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String emoji = emojiField.getText().trim();
                String name  = nameField.getText().trim();
                int    price = Integer.parseInt(priceField.getText().trim());
                double stock = Double.parseDouble(stockField.getText().trim());
                if (name.isEmpty()) throw new IllegalArgumentException("Name required");
                if (price < 0 || stock < 0) throw new NumberFormatException();
                ProductRegistry.addProduct(emoji, name, Math.max(0, price), Math.max(0, stock));
                rebuildTable(summaryLabels);
                model.fireTableDataChanged();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Please fill all fields correctly.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ── Toast notification ─────────────────────────────────────────────────────
    private void showToast(String msg) {
        JWindow toast = new JWindow(SwingUtilities.getWindowAncestor(this) instanceof java.awt.Window
            ? (java.awt.Window) SwingUtilities.getWindowAncestor(this) : null);
        JLabel lbl = new JLabel("  " + msg + "  ", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(100, 210, 100));
        lbl.setOpaque(true);
        lbl.setBackground(new Color(20, 40, 20));
        lbl.setBorder(BorderFactory.createCompoundBorder(
            new Login.RoundBorder(new Color(60, 120, 60), 8),
            new EmptyBorder(8, 16, 8, 16)
        ));
        toast.add(lbl);
        toast.pack();
        // Position near bottom-right of parent
        java.awt.Point loc = getLocationOnScreen();
        toast.setLocation(loc.x + getWidth() - toast.getWidth() - 20,
                          loc.y + getHeight() - toast.getHeight() - 20);
        toast.setVisible(true);
        new javax.swing.Timer(2200, ev -> toast.dispose()) {{ setRepeats(false); start(); }};
    }
}