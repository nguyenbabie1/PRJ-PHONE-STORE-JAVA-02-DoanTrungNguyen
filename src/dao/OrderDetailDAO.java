package dao;

import model.OrderDetail;
import model.TopSeller;

import java.sql.SQLException;
import java.util.List;

public interface OrderDetailDAO {
    void insertMany(int orderId, List<OrderDetail> details) throws SQLException;

    List<OrderDetail> findByOrderId(int orderId) throws SQLException;

    List<TopSeller> top5BestSellersThisMonth() throws SQLException;
}

