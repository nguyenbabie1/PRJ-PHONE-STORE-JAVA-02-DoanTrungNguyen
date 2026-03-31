package dao;

import model.Product;

import java.sql.SQLException;
import java.util.List;

public interface ProductDAO {
    void insert(Product product) throws SQLException;

    void update(Product product) throws SQLException;

    void delete(int id) throws SQLException;

    List<Product> findAll() throws SQLException;

    Product findById(int id) throws SQLException;

    List<Product> searchByName(String keyword) throws SQLException;

    List<Product> findByCategoryId(int categoryId) throws SQLException;

    // Only show items that currently have stock > 0
    List<Product> findAvailable() throws SQLException;

    // Search by brand keyword and price range (inclusive)
    List<Product> searchByBrandAndPrice(String brandKeyword, double minPrice, double maxPrice) throws SQLException;

    List<Product> findAllOrderByPrice(boolean ascending) throws SQLException;
}

