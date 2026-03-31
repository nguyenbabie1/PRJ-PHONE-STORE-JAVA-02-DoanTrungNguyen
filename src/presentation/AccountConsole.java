package presentation;

import model.User;
import service.AccountService;

import java.util.Scanner;

public class AccountConsole {
    private final AccountService accountService = new AccountService();

    public User run(Scanner sc) {
        while (true) {
            System.out.println("===== TÀI KHOẢN =====");
            System.out.println("1. Đăng ký");
            System.out.println("2. Đăng nhập");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    registerFlow(sc);
                    break;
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

    private void registerFlow(Scanner sc) {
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

        try {
            accountService.registerCustomer(name, email, password, phone, address);
            System.out.println("Đăng ký thành công.");
        } catch (RuntimeException e) {
            System.out.println("Đăng ký thất bại: " + e.getMessage());
        }
    }

    private User loginFlow(Scanner sc) {
        System.out.print("Email: ");
        String email = sc.nextLine().trim();

        System.out.print("Mật khẩu: ");
        String password = sc.nextLine().trim();

        try {
            User u = accountService.login(email, password);
            System.out.println("Đăng nhập thành công. Role: " + u.getRole());
            return u;
        } catch (RuntimeException e) {
            System.out.println("Đăng nhập thất bại: " + e.getMessage());
            return null;
        }
    }
}
