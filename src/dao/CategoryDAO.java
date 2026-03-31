package dao;

import model.Category;

import java.sql.SQLException;
import java.util.List;

public interface CategoryDAO {
    void insert(Category category) throws SQLException;

    void update(Category category) throws SQLException;

    void delete(int id) throws SQLException;

    List<Category> findAll() throws SQLException;

    Category findById(int id) throws SQLException;
}

