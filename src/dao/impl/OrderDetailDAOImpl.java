package dao.impl;

import dao.OrderDetailDAO;
import model.OrderDetail;
import model.TopSeller;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderDetailDAOImpl implements OrderDetailDAO {
    @Override
    public void insertMany(int orderId, List<OrderDetail> details) throws SQLException {
        if (details == null || details.isEmpty()) return;

        String sql = "INSERT INTO order_details(order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (OrderDetail d : details) {
                ps.setInt(1, orderId);
                ps.setInt(2, d.getProductId());
                ps.setInt(3, d.getQuantity());
                ps.setDouble(4, d.getPrice());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    @Override
    public List<OrderDetail> findByOrderId(int orderId) throws SQLException {
        String sql = "SELECT od.id, od.order_id, od.product_id, p.name AS product_name, od.quantity, od.price " +
                "FROM order_details od " +
                "JOIN products p ON p.id = od.product_id " +
                "WHERE od.order_id = ?";
        List<OrderDetail> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderDetail d = new OrderDetail();
                    d.setId(rs.getInt("id"));
                    d.setOrderId(rs.getInt("order_id"));
                    d.setProductId(rs.getInt("product_id"));
                    d.setProductName(rs.getString("product_name"));
                    d.setQuantity(rs.getInt("quantity"));
                    d.setPrice(rs.getDouble("price"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    @Override
    public List<TopSeller> top5BestSellersThisMonth() throws SQLException {
        String sql =
                "SELECT od.product_id, p.name AS product_name, SUM(od.quantity) AS total_qty " +
                "FROM order_details od " +
                "JOIN orders o ON o.id = od.order_id " +
                "JOIN products p ON p.id = od.product_id " +
                "WHERE o.status = 'DELIVERED' " +
                "  AND YEAR(o.created_at) = YEAR(CURDATE()) AND MONTH(o.created_at) = MONTH(CURDATE()) " +
                "GROUP BY od.product_id, p.name " +
                "ORDER BY total_qty DESC " +
                "LIMIT 5";

        List<TopSeller> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TopSeller ts = new TopSeller();
                ts.setProductId(rs.getInt("product_id"));
                ts.setProductName(rs.getString("product_name"));
                ts.setTotalQuantity(rs.getInt("total_qty"));
                list.add(ts);
            }
        }
        return list;
    }
}

