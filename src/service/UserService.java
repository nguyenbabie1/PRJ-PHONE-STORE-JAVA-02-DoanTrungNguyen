package service;

import dao.UserDAO;
import dao.impl.UserDAOImpl;
import model.User;
import util.Constants;
import util.PasswordUtil;
import util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class UserService {
    private final UserDAO userDAO = new UserDAOImpl();

    public void registerCustomer(String name, String email, String plainPassword, String phone, String address) {
        ValidationUtil.validateNotBlank(name, "Tên");
        ValidationUtil.validateEmail(email);
        ValidationUtil.validatePassword(plainPassword);
        ValidationUtil.validatePhone(phone);
        ValidationUtil.validateNotBlank(address, "Địa chỉ");

        String hashed = PasswordUtil.hashPassword(plainPassword);

        User user = new User();
        user.setName(name.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPassword(hashed);
        user.setPhone(phone.replaceAll("\\D", ""));
        user.setAddress(address.trim());
        user.setRole(Constants.ROLE_CUSTOMER);

        try {
            userDAO.insert(user);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể đăng ký: " + e.getMessage(), e);
        }
    }

    public User login(String email, String plainPassword) {
        ValidationUtil.validateNotBlank(email, "Email");
        ValidationUtil.validateEmail(email);
        ValidationUtil.validateNotBlank(plainPassword, "Mật khẩu");

        String normalizedEmail = email.trim().toLowerCase();
        try {
            User user = userDAO.findByEmail(normalizedEmail);
            if (user == null) {
                throw new IllegalArgumentException("Email không tồn tại");
            }
            boolean ok = PasswordUtil.verifyPassword(plainPassword, user.getPassword());
            if (!ok) {
                throw new IllegalArgumentException("Sai mật khẩu");
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Không thể đăng nhập: " + e.getMessage(), e);
        }
    }

    // Admin/Customer: chỉ cập nhật thông tin hồ sơ cơ bản (không đổi email/password/role)
    public void updateProfile(int userId, String name, String phone, String address) {
        if (userId <= 0) throw new IllegalArgumentException("userId không hợp lệ");
        ValidationUtil.validateNotBlank(name, "Tên");
        ValidationUtil.validatePhone(phone);
        ValidationUtil.validateNotBlank(address, "Địa chỉ");
        String addr = address.trim();

        try {
            userDAO.updateProfile(userId, name.trim(), phone.replaceAll("\\D", ""), addr);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể cập nhật hồ sơ: " + e.getMessage(), e);
        }
    }

    public List<User> listCustomers() {
        try {
            return userDAO.findAllCustomers();
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy danh sách khách hàng: " + e.getMessage(), e);
        }
    }

    public User findById(int id) {
        try {
            return userDAO.findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể lấy user theo id: " + e.getMessage(), e);
        }
    }
}

