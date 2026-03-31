package presentation;

import model.User;
import service.UserService;

import java.util.Scanner;

public class AuthMenu {
    private final UserService userService = new UserService();

    public User run(Scanner sc) {
        while (true) {
            System.out.println("===== ĐĂNG NHẬP / ĐĂNG KÝ =====");
            System.out.println("1. Đăng ký");
            System.out.println("2. Đăng nhập");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": {
                    User u = registerFlow(sc);
                    if (u != null) return u;
                    break;
                }
                case "2": {
                    User u = loginFlow(sc);
                    if (u != null) return u;
                    break;
                }
                case "0":
                    return null;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    break;
            }
        }
    }

    private User registerFlow(Scanner sc) {
        try {
            System.out.print("Tên: ");
            String name = sc.nextLine().trim();

            System.out.print("Email: ");
            String email = sc.nextLine().trim();

            System.out.print("Mật khẩu: ");
            String password = sc.nextLine().trim();

            System.out.print("Số điện thoại: ");
            String phone = sc.nextLine().trim();

            System.out.print("Địa chỉ: ");
            String address = sc.nextLine().trim();

            userService.registerCustomer(name, email, password, phone, address);
            System.out.println("Đăng ký thành công. Vui lòng đăng nhập lại.");
            return null;
        } catch (RuntimeException e) {
            System.out.println("Đăng ký thất bại: " + e.getMessage());
            return null;
        }
    }

    private User loginFlow(Scanner sc) {
        try {
            System.out.print("Email: ");
            String email = sc.nextLine().trim();

            System.out.print("Mật khẩu: ");
            String password = sc.nextLine().trim();

            User u = userService.login(email, password);
            System.out.println("Đăng nhập thành công. Role: " + u.getRole());
            return u;
        } catch (RuntimeException e) {
            System.out.println("Đăng nhập thất bại: " + e.getMessage());
            return null;
        }
    }
}
