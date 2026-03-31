package service;

import dao.CategoryDAO;
import dao.impl.CategoryDAOImpl;
import model.Category;
import util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class CategoryService {
    private final CategoryDAO dao = new CategoryDAOImpl();

    public void add(Category c) {
        ValidationUtil.validateNotBlank(c.getName(), "Tên danh mục");
        try {
            dao.insert(c);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể thêm danh mục: " + e.getMessage(), e);
        }
    }

    public void update(Category c) {
        ValidationUtil.validateNotBlank(c.getName(), "Tên danh mục");
        if (c.getId() <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        try {
            dao.update(c);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể sửa danh mục: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        if (id <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        try {
            dao.delete(id);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể xóa danh mục: " + e.getMessage(), e);
        }
    }

    public List<Category> listAll() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy danh mục: " + e.getMessage(), e);
        }
    }
}

