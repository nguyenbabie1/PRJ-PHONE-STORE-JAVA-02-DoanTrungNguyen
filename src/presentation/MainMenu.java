package presentation;

import model.User;
import util.Constants;
import java.util.Scanner;

public class MainMenu {
    public void run(Scanner sc) {
        AuthMenu authMenu = new AuthMenu();
        CategoryMenu categoryMenu = new CategoryMenu();
        ProductMenu productMenu = new ProductMenu();
        OrderMenu orderMenu = new OrderMenu();
        ProfileMenu profileMenu = new ProfileMenu();
        AdminCustomerMenu adminCustomerMenu = new AdminCustomerMenu();

        User current = null;
        while (true) {
            if (current == null) {
                current = authMenu.run(sc);
                if (current == null) {
                    System.out.println("Tạm biệt!");
                    return;
                }
                System.out.println("Chào mừng " + current.getName() + " (" + current.getRole() + ")");
            }

            boolean isAdmin = Constants.ROLE_ADMIN.equals(current.getRole());
            if (isAdmin) {
                System.out.println("===== MENU ADMIN =====");
                System.out.println("1. Quản lý Danh mục");
                System.out.println("2. Quản lý Sản phẩm");
                System.out.println("3. Quản lý Đơn hàng");
                System.out.println("4. Quản lý khách hàng");
                System.out.println("0. Đăng xuất");
                System.out.print("Chọn: ");

                String choice = sc.nextLine().trim();
                switch (choice) {
                    case "1":
                        categoryMenu.run(sc, current);
                        break;
                    case "2":
                        productMenu.run(sc, current);
                        break;
                    case "3":
                        orderMenu.run(sc, current);
                        break;
                    case "4":
                        adminCustomerMenu.run(sc);
                        break;
                    case "0":
                        current = null;
                        break;
                    default:
                        System.out.println("Lựa chọn không hợp lệ.");
                        break;
                }
            } else {
                System.out.println("===== MENU KHÁCH HÀNG =====");
                System.out.println("1. Xem Danh mục");
                System.out.println("2. Xem / Tìm Sản phẩm");
                System.out.println("3. Giỏ hàng / Đặt hàng");
                System.out.println("4. Cập nhật thông tin nhận hàng");
                System.out.println("0. Đăng xuất");
                System.out.print("Chọn: ");

                String choice = sc.nextLine().trim();
                switch (choice) {
                    case "1":
                        categoryMenu.run(sc, current);
                        break;
                    case "2":
                        productMenu.run(sc, current);
                        break;
                    case "3":
                        orderMenu.run(sc, current);
                        break;
                    case "4":
                        profileMenu.run(sc, current);
                        break;
                    case "0":
                        current = null;
                        break;
                    default:
                        System.out.println("Lựa chọn không hợp lệ.");
                        break;
                }
            }
        }
    }
}
