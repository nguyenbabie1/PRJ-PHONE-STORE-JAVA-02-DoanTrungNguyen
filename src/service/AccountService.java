package service;

import dao.UserDAO;
import dao.UserDAOImpl;
import model.User;
import util.PasswordUtils;
import util.ValidationUtil;

import java.sql.SQLException;

public class AccountService {
    private final UserDAO userDAO = new UserDAOImpl();

    public void registerCustomer(String name, String email, String plainPassword, String phone, String address) {
        validateRegisterFields(name, email, plainPassword, phone, address);

        String hashed = PasswordUtils.hashPassword(plainPassword);

        User user = new User();
        user.setName(name.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPassword(hashed);
        user.setPhone(phone.replaceAll("\\D", ""));
        user.setAddress(address.trim());
        user.setRole("CUSTOMER");

        try {
            userDAO.insert(user);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể đăng ký tài khoản: " + e.getMessage(), e);
        }
    }

    public User login(String email, String plainPassword) {
        if (email == null || plainPassword == null) {
            throw new IllegalArgumentException("Email và mật khẩu không được rỗng");
        }
        ValidationUtil.validateEmail(email);

        String normalizedEmail = email.trim().toLowerCase();

        try {
            User user = userDAO.findByEmail(normalizedEmail);
            if (user == null) {
                throw new IllegalArgumentException("Email không tồn tại");
            }

            boolean ok = PasswordUtils.verifyPassword(plainPassword, user.getPassword());
            if (!ok) {
                throw new IllegalArgumentException("Sai mật khẩu");
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Không thể đăng nhập: " + e.getMessage(), e);
        }
    }

    private void validateRegisterFields(String name, String email, String plainPassword, String phone, String address) {
        ValidationUtil.validateNotBlank(name, "Tên");
        ValidationUtil.validateEmail(email);
        ValidationUtil.validatePassword(plainPassword);
        ValidationUtil.validatePhone(phone);
        ValidationUtil.validateNotBlank(address, "Địa chỉ");
    }
}

