package dao;

import model.User;

import java.util.List;
import java.sql.SQLException;

public interface UserDAO {
    void insert(User user) throws SQLException;

    User findByEmail(String email) throws SQLException;

    List<User> findAllCustomers() throws SQLException;

    User findById(int id) throws SQLException;

    void updateProfile(int id, String name, String phone, String address) throws SQLException;
}

