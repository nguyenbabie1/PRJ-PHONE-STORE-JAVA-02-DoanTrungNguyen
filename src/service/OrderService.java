package service;

import dao.OrderDAO;
import dao.OrderDetailDAO;
import dao.impl.OrderDAOImpl;
import dao.impl.OrderDetailDAOImpl;
import model.Order;
import model.OrderDetail;
import model.Product;
import model.TopSeller;
import util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class OrderService {
    private final OrderDAO orderDAO = new OrderDAOImpl();
    private final OrderDetailDAO orderDetailDAO = new OrderDetailDAOImpl();

    public int placeOrder(int userId, Map<Integer, Integer> productQuantities) {
        if (userId <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        if (productQuantities == null || productQuantities.isEmpty()) throw new IllegalArgumentException("Giỏ hàng trống");


        for (Map.Entry<Integer, Integer> e : productQuantities.entrySet()) {
            int qty = e.getValue() == null ? 0 : e.getValue();
            ValidationUtil.validateQuantity(qty);
        }

        try {
            return orderDAO.placeOrder(userId, productQuantities);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể đặt hàng: " + e.getMessage(), e);
        }
    }

    public List<Order> listOrdersByUserId(int userId) {
        if (userId <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        try {
            return orderDAO.findByUserId(userId);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy đơn hàng: " + e.getMessage(), e);
        }
    }

    public List<Order> listAllOrders() {
        try {
            return orderDAO.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy đơn hàng: " + e.getMessage(), e);
        }
    }

    public List<OrderDetail> listOrderDetails(int orderId) {
        if (orderId <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        try {
            return orderDetailDAO.findByOrderId(orderId);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy chi tiết đơn: " + e.getMessage(), e);
        }
    }

    public void updateStatus(int orderId, String status) {
        if (orderId <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        try {
            orderDAO.updateStatus(orderId, status);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể cập nhật trạng thái: " + e.getMessage(), e);
        }
    }

    public List<TopSeller> top5BestSellersThisMonth() {
        try {
            return orderDetailDAO.top5BestSellersThisMonth();
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy báo cáo: " + e.getMessage(), e);
        }
    }

    public double revenueDeliveredThisMonth() {
        try {
            return orderDAO.revenueDeliveredThisMonth();
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy doanh thu: " + e.getMessage(), e);
        }
    }

    public double revenueDeliveredAllTime() {
        try {
            return orderDAO.revenueDeliveredAllTime();
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy doanh thu: " + e.getMessage(), e);
        }
    }
}

