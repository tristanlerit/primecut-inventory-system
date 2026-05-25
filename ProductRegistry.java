import java.sql.*;
import java.util.*;

/**
 * ProductRegistry — DB-backed version.
 * Reads from and writes to the `products` table.
 * Change listeners fire on every mutating operation so
 * ProductsPanel and OrdersPanel stay in sync automatically.
 */
public class ProductRegistry {

    // ── Product model ─────────────────────────────────────────────────────────
    public static class Product {
        public int    dbId;        // primary key in DB
        public String emoji;
        public String name;
        public int    pricePerKg;
        public double stockKg;

        public Product(int dbId, String emoji, String name, int pricePerKg, double stockKg) {
            this.dbId       = dbId;
            this.emoji      = emoji;
            this.name       = name;
            this.pricePerKg = pricePerKg;
            this.stockKg    = stockKg;
        }

        public boolean isAvailable() { return stockKg > 0; }

        public String status() {
            if (stockKg <= 0)  return "Out of Stock";
            if (stockKg <= 10) return "Low Stock";
            return "In Stock";
        }
    }

    // ── In-memory cache ───────────────────────────────────────────────────────
    private static final List<Product> products  = new ArrayList<>();
    private static final List<Runnable> listeners = new ArrayList<>();

    // Load from DB once on first access
    static { refresh(); }

    // ── Change listeners ──────────────────────────────────────────────────────
    public static void addChangeListener(Runnable r) { listeners.add(r); }

    private static void fireChange() {
        for (Runnable r : listeners)
            javax.swing.SwingUtilities.invokeLater(r);
    }

    // ── Reload from DB ────────────────────────────────────────────────────────
    public static void refresh() {
        products.clear();
        String sql = "SELECT id, emoji, name, price_per_kg, stock_kg FROM products WHERE is_active = 1 ORDER BY id";
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(new Product(
                    rs.getInt("id"),
                    rs.getString("emoji"),
                    rs.getString("name"),
                    rs.getInt("price_per_kg"),
                    rs.getDouble("stock_kg")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ── API ───────────────────────────────────────────────────────────────────

    public static List<Product> getProducts() {
        return Collections.unmodifiableList(products);
    }

    public static void updateStock(int index, double newStockKg) {
        Product p = products.get(index);
        String sql = "UPDATE products SET stock_kg = ? WHERE id = ?";
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, newStockKg);
            ps.setInt(2, p.dbId);
            ps.executeUpdate();
            p.stockKg = newStockKg;
        } catch (SQLException e) { e.printStackTrace(); }
        fireChange();
    }

    public static void updatePrice(int index, int newPrice) {
        Product p = products.get(index);
        String sql = "UPDATE products SET price_per_kg = ? WHERE id = ?";
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, newPrice);
            ps.setInt(2, p.dbId);
            ps.executeUpdate();
            p.pricePerKg = newPrice;
        } catch (SQLException e) { e.printStackTrace(); }
        fireChange();
    }

    public static void addProduct(String emoji, String name, int pricePerKg, double stockKg) {
        String sql = "INSERT INTO products (emoji, name, price_per_kg, stock_kg) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, emoji);
            ps.setString(2, name);
            ps.setInt(3, pricePerKg);
            ps.setDouble(4, stockKg);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                products.add(new Product(keys.getInt(1), emoji, name, pricePerKg, stockKg));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        fireChange();
    }

    public static void removeProduct(int index) {
        Product p = products.get(index);
        String sql = "UPDATE products SET is_active = 0 WHERE id = ?";
        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.dbId);
            ps.executeUpdate();
            products.remove(index);
        } catch (SQLException e) { e.printStackTrace(); }
        fireChange();
    }
}