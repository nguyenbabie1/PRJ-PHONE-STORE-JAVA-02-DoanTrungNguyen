package presentation;

import model.User;
import service.UserService;
import util.ValidationUtil;

import java.util.Scanner;

public class ProfileMenu {
    private final UserService userService = new UserService();

    public void run(Scanner sc, User currentUser) {
        if (currentUser == null) {
            System.out.println("Bạn chưa đăng nhập.");
            return;
        }

        while (true) {
            System.out.println("===== HỒ SƠ & ĐỊA CHỈ NHẬN HÀNG =====");
            System.out.println("Tên hiện tại: " + currentUser.getName());
            System.out.println("Email (không đổi): " + currentUser.getEmail());
            System.out.println("SĐT hiện tại: " + currentUser.getPhone());
            System.out.println("Địa chỉ hiện tại: " + currentUser.getAddress());
            System.out.println("------------------------------------");
            System.out.println("1. Cập nhật thông tin");
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    try {
                        System.out.print("Tên: ");
                        String name = sc.nextLine().trim();

                        System.out.print("Số điện thoại: ");
                        String phone = sc.nextLine().trim();

                        System.out.print("Địa chỉ: ");
                        String address = sc.nextLine().trim();

                        ValidationUtil.validateNotBlank(name, "Tên");
                        ValidationUtil.validatePhone(phone);

                        userService.updateProfile(currentUser.getId(), name, phone, address);
                        currentUser.setName(name);
                        currentUser.setPhone(phone);
                        currentUser.setAddress(address);

                        System.out.println("Cập nhật thành công.");
                    } catch (RuntimeException e) {
                        System.out.println("Cập nhật thất bại: " + e.getMessage());
                    }
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    break;
            }
        }
    }
}
