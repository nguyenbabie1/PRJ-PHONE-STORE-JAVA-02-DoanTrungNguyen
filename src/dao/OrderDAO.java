package dao;

import model.Order;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface OrderDAO {
    int placeOrder(int userId, Map<Integer, Integer> productQuantities) throws SQLException;

    void updateStatus(int orderId, String status) throws SQLException;

    List<Order> findByUserId(int userId) throws SQLException;

    List<Order> findAll() throws SQLException;

    double revenueDeliveredThisMonth() throws SQLException;

    double revenueDeliveredAllTime() throws SQLException;
}

