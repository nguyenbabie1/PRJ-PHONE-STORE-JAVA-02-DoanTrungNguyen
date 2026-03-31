package dao.impl;

import dao.OrderDAO;
import model.Order;
import model.Product;
import util.DBConnection;
import util.Constants;
import util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderDAOImpl implements OrderDAO {
    @Override
    public int placeOrder(int userId, Map<Integer, Integer> productQuantities) throws SQLException {
        if (productQuantities == null || productQuantities.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng trống");
        }

        // Transaction: insert orders -> order_details -> update stock
        String lockSql = "SELECT price, stock FROM products WHERE id = ? FOR UPDATE";
        String insertOrderSql = "INSERT INTO orders(user_id, total_price, status) VALUES (?, ?, ?)";
        String insertDetailSql = "INSERT INTO order_details(order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        String updateStockSql = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";

        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            double total = 0.0;
            // First pass: validate stock and compute total
            List<int[]> lines = new ArrayList<>(); // {productId, qty}
            for (Map.Entry<Integer, Integer> e : productQuantities.entrySet()) {
                int productId = e.getKey();
                int qty = e.getValue() == null ? 0 : e.getValue();
                ValidationUtil.validateQuantity(qty);

                try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                    ps.setInt(1, productId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Không tồn tại sản phẩm id=" + productId);
                        }
                        double price = rs.getDouble("price");
                        int stock = rs.getInt("stock");
                        ValidationUtil.validateStockAvailable(stock);
                        if (stock < qty) {
                            throw new IllegalArgumentException("Sản phẩm " + productId + " không đủ hàng. Tồn: " + stock);
                        }
                        total += price * qty;
                        lines.add(new int[]{productId, qty});
                    }
                }
            }

            int orderId;
            try (PreparedStatement ps = conn.prepareStatement(insertOrderSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setDouble(2, total);
                ps.setString(3, "PENDING");
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) throw new SQLException("Không lấy được order_id");
                    orderId = rs.getInt(1);
                }
            }

            // Second pass: insert details + update stock
            for (int[] line : lines) {
                int productId = line[0];
                int qty = line[1];

                double unitPrice;
                // get unit price again (price is stable, but keep simple)
                try (PreparedStatement ps = conn.prepareStatement("SELECT price, stock FROM products WHERE id = ?")) {
                    ps.setInt(1, productId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Không tồn tại sản phẩm id=" + productId);
                        unitPrice = rs.getDouble("price");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertDetailSql)) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, productId);
                    ps.setInt(3, qty);
                    ps.setDouble(4, unitPrice);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(updateStockSql)) {
                    ps.setInt(1, qty);
                    ps.setInt(2, productId);
                    ps.setInt(3, qty);
                    int affected = ps.executeUpdate();
                    if (affected == 0) {
                        throw new IllegalArgumentException("Cập nhật kho thất bại cho productId=" + productId);
                    }
                }
            }

            conn.commit();
            return orderId;
        } catch (Exception e) {
            conn.rollback();
            if (e instanceof SQLException) throw (SQLException) e;
            if (e instanceof RuntimeException) throw (RuntimeException) e;
            throw new RuntimeException(e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            conn.close();
        }
    }

    @Override
    public void updateStatus(int orderId, String status) throws SQLException {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status không hợp lệ");
        }
        if (!isValidStatus(status)) {
            throw new IllegalArgumentException("status không hợp lệ: " + status);
        }

        // Transaction: lock order -> validate transition -> (refund if cancel) -> update status
        String lockOrderSql = "SELECT status FROM orders WHERE id = ? FOR UPDATE";
        String updateOrderSql = "UPDATE orders SET status = ? WHERE id = ?";
        String refundStockSql =
                "UPDATE products p " +
                        "JOIN order_details od ON od.product_id = p.id " +
                        "SET p.stock = p.stock + od.quantity " +
                        "WHERE od.order_id = ?";

        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            String oldStatus;
            try (PreparedStatement lockPs = conn.prepareStatement(lockOrderSql);
                 PreparedStatement updatePs = conn.prepareStatement(updateOrderSql)) {
                lockPs.setInt(1, orderId);
                try (ResultSet rs = lockPs.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Không tìm thấy orderId=" + orderId);
                    }
                    oldStatus = rs.getString("status");
                }

                if (oldStatus.equals(status)) {
                    conn.commit();
                    return; // no-op
                }

                if (!isAllowedTransition(oldStatus, status)) {
                    throw new IllegalArgumentException("Không thể chuyển từ " + oldStatus + " sang " + status);
                }

                if (Constants.ORDER_STATUS_CANCELLED.equals(status)
                        && !Constants.ORDER_STATUS_CANCELLED.equals(oldStatus)) {
                    try (PreparedStatement refundPs = conn.prepareStatement(refundStockSql)) {
                        refundPs.setInt(1, orderId);
                        refundPs.executeUpdate();
                    }
                }

                updatePs.setString(1, status);
                updatePs.setInt(2, orderId);
                updatePs.executeUpdate();
            }

            conn.commit();
        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            if (e instanceof SQLException) throw (SQLException) e;
            if (e instanceof RuntimeException) throw (RuntimeException) e;
            throw new RuntimeException(e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            conn.close();
        }
    }

    @Override
    public List<Order> findByUserId(int userId) throws SQLException {
        String sql = "SELECT id, user_id, total_price, status, created_at FROM orders WHERE user_id = ? ORDER BY id DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order();
                    o.setId(rs.getInt("id"));
                    o.setUserId(rs.getInt("user_id"));
                    o.setTotalPrice(rs.getDouble("total_price"));
                    o.setStatus(rs.getString("status"));
                    o.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(o);
                }
            }
        }
        return list;
    }

    @Override
    public List<Order> findAll() throws SQLException {
        String sql = "SELECT id, user_id, total_price, status, created_at FROM orders ORDER BY id DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setUserId(rs.getInt("user_id"));
                o.setTotalPrice(rs.getDouble("total_price"));
                o.setStatus(rs.getString("status"));
                o.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(o);
            }
        }
        return list;
    }

    @Override
    public double revenueDeliveredThisMonth() throws SQLException {
        String sql =
                "SELECT COALESCE(SUM(total_price), 0) AS total_revenue " +
                        "FROM orders " +
                        "WHERE status = ? " +
                        "  AND YEAR(created_at) = YEAR(CURDATE()) " +
                        "  AND MONTH(created_at) = MONTH(CURDATE())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Constants.ORDER_STATUS_DELIVERED);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("total_revenue");
                return 0.0;
            }
        }
    }

    @Override
    public double revenueDeliveredAllTime() throws SQLException {
        String sql =
                "SELECT COALESCE(SUM(total_price), 0) AS total_revenue " +
                        "FROM orders " +
                        "WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Constants.ORDER_STATUS_DELIVERED);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("total_revenue");
                return 0.0;
            }
        }
    }

    private boolean isValidStatus(String status) {
        return Constants.ORDER_STATUS_PENDING.equals(status)
                || Constants.ORDER_STATUS_SHIPPING.equals(status)
                || Constants.ORDER_STATUS_DELIVERED.equals(status)
                || Constants.ORDER_STATUS_CANCELLED.equals(status);
    }

    private boolean isAllowedTransition(String from, String to) {
        // Allowed transitions:
        // PENDING -> SHIPPING / CANCELLED
        // SHIPPING -> DELIVERED / CANCELLED
        // DELIVERED -> (none)
        // CANCELLED -> (none)
        if (from == null || to == null) return false;
        if (Constants.ORDER_STATUS_PENDING.equals(from)) {
            return Constants.ORDER_STATUS_SHIPPING.equals(to) || Constants.ORDER_STATUS_CANCELLED.equals(to);
        }
        if (Constants.ORDER_STATUS_SHIPPING.equals(from)) {
            return Constants.ORDER_STATUS_DELIVERED.equals(to) || Constants.ORDER_STATUS_CANCELLED.equals(to);
        }
        return false;
    }
}

