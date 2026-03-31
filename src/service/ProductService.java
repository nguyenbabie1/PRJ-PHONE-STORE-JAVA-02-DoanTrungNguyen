package service;

import dao.ProductDAO;
import dao.impl.ProductDAOImpl;
import model.Product;
import util.ValidationUtil;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductService {
    private final ProductDAO dao = new ProductDAOImpl();

    public void add(Product p) {
        validateProductRequiredFields(p);
        ValidationUtil.validatePositivePrice(p.getPrice());
        ValidationUtil.validatePositiveStock(p.getStock());
        if (p.getCategoryId() <= 0) throw new IllegalArgumentException("Id không hợp lệ");

        try {
            dao.insert(p);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể thêm sản phẩm: " + e.getMessage(), e);
        }
    }

    public void update(Product p) {
        if (p.getId() <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        validateProductRequiredFields(p);
        ValidationUtil.validatePositivePrice(p.getPrice());
        if (p.getStock() < 0) throw new IllegalArgumentException("Stock không hợp lệ");
        if (p.getCategoryId() <= 0) throw new IllegalArgumentException("Id không hợp lệ");

        try {
            dao.update(p);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể sửa sản phẩm: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        if (id <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        try {
            dao.delete(id);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể xóa sản phẩm: " + e.getMessage(), e);
        }
    }

    public List<Product> listAll() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy sản phẩm: " + e.getMessage(), e);
        }
    }

    public Product findById(int id) {
        try {
            return dao.findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy sản phẩm: " + e.getMessage(), e);
        }
    }

    public List<Product> searchByName(String keyword) {
        try {
            return dao.searchByName(keyword);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể search sản phẩm: " + e.getMessage(), e);
        }
    }

    public List<Product> listByCategoryId(int categoryId) {
        if (categoryId <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        try {
            return dao.findByCategoryId(categoryId);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy sản phẩm theo danh mục: " + e.getMessage(), e);
        }
    }

    public List<Product> listAvailableProducts() {
        try {
            return dao.findAvailable();
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy sản phẩm còn hàng: " + e.getMessage(), e);
        }
    }

    public List<Product> searchByBrandAndPrice(String brandKeyword, double minPrice, double maxPrice) {
        ValidationUtil.validateNotBlank(brandKeyword, "Hãng điện thoại");
        if (minPrice < 0) throw new IllegalArgumentException("Giá tối thiểu không hợp lệ");
        if (maxPrice < 0) throw new IllegalArgumentException("Giá tối đa không hợp lệ");
        if (minPrice > maxPrice) throw new IllegalArgumentException("Giá tối thiểu phải <= giá tối đa");
        try {
            return dao.searchByBrandAndPrice(brandKeyword, minPrice, maxPrice);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể tìm sản phẩm theo hãng/giá: " + e.getMessage(), e);
        }
    }


    public List<Product> listAvailableFiltered(String brandKeyword, Double minPrice, Double maxPrice) {
        try {
            List<Product> list = dao.findAvailable();
            return filterProducts(list, brandKeyword, minPrice, maxPrice);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy sản phẩm: " + e.getMessage(), e);
        }
    }

    public List<Product> listAllOrderByPrice(boolean ascending) {
        try {
            return dao.findAllOrderByPrice(ascending);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy sản phẩm: " + e.getMessage(), e);
        }
    }

    public List<Product> listAvailableOrderByPrice(boolean ascending) {
        try {
            List<Product> list = dao.findAvailable();
            list.sort((a, b) -> {
                int cmp = Double.compare(a.getPrice(), b.getPrice());
                if (!ascending) cmp = -cmp;
                if (cmp != 0) return cmp;
                return Integer.compare(a.getId(), b.getId());
            });
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy sản phẩm: " + e.getMessage(), e);
        }
    }

    public List<Product> searchByNameFiltered(String keyword, boolean onlyInStock) {
        List<Product> list = searchByName(keyword);
        if (onlyInStock) {
            list.removeIf(p -> p.getStock() <= 0);
        }
        return list;
    }

    private static void validateProductRequiredFields(Product p) {
        ValidationUtil.validateNotBlank(p.getName(), "Tên sản phẩm");
        ValidationUtil.validateNotBlank(p.getBrand(), "Hãng");
        ValidationUtil.validateNotBlank(p.getStorage(), "Dung lượng");
        ValidationUtil.validateNotBlank(p.getColor(), "Màu sắc");
        ValidationUtil.validateNotBlank(p.getDescription(), "Mô tả");
    }

    private static List<Product> filterProducts(List<Product> source, String brandKeyword, Double minPrice, Double maxPrice) {
        List<Product> out = new ArrayList<>();
        String brandLower = (brandKeyword == null || brandKeyword.isBlank()) ? null : brandKeyword.trim().toLowerCase(Locale.ROOT);
        for (Product p : source) {
            if (brandLower != null) {
                String b = p.getBrand() == null ? "" : p.getBrand().toLowerCase(Locale.ROOT);
                if (!b.contains(brandLower)) continue;
            }
            if (minPrice != null && p.getPrice() < minPrice) continue;
            if (maxPrice != null && p.getPrice() > maxPrice) continue;
            out.add(p);
        }
        return out;
    }
}

