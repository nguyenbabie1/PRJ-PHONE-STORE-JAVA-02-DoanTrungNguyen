package presentation;

import model.Order;
import model.User;
import service.OrderService;
import service.UserService;
import util.MoneyFormat;
import util.ValidationUtil;

import java.util.List;
import java.util.Scanner;

public class AdminCustomerMenu {
    private final UserService userService = new UserService();
    private final OrderService orderService = new OrderService();

    public void run(Scanner sc) {
        while (true) {
            System.out.println("===== ADMIN - QUẢN LÝ KHÁCH HÀNG =====");
            System.out.println("1. Danh sách khách hàng");
            System.out.println("2. Xem chi tiết khách hàng");
            System.out.println("3. Xem lịch sử đơn của khách hàng");
            System.out.println("4. Cập nhật SĐT/Địa chỉ giao hàng (cho khách)");
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    List<User> customers = userService.listCustomers();
                    if (customers == null || customers.isEmpty()) {
                        System.out.println("(Trống)");
                    } else {
                        for (User u : customers) {
                            System.out.println("User#" + u.getId() + " | " + u.getName() + " | " + u.getEmail()
                                    + " | phone=" + u.getPhone());
                        }
                    }
                    break;
                case "2":
                    System.out.print("Id: ");
                    int userId = Integer.parseInt(sc.nextLine().trim());
                    User u = userService.findById(userId);
                    if (u == null || !"CUSTOMER".equals(u.getRole())) {
                        System.out.println("Không tìm thấy customer với Id=" + userId);
                        break;
                    }
                    System.out.println("- User#" + u.getId() + ":");
                    System.out.println("- name=" + u.getName());
                    System.out.println("- email=" + u.getEmail());
                    System.out.println("- phone=" + u.getPhone());
                    System.out.println("- address=" + u.getAddress());
                    break;
                case "3":
                    System.out.print("Id: ");
                    int userId3 = Integer.parseInt(sc.nextLine().trim());
                    User u3 = userService.findById(userId3);
                    if (u3 == null || !"CUSTOMER".equals(u3.getRole())) {
                        System.out.println("Không tìm thấy customer với Id=" + userId3);
                        break;
                    }
                    List<Order> orders = orderService.listOrdersByUserId(userId3);
                    if (orders == null || orders.isEmpty()) {
                        System.out.println("(Chưa có đơn)");
                    } else {
                        for (Order o : orders) {
                            System.out.println("Order#" + o.getId() + " | total=" + MoneyFormat.vnd(o.getTotalPrice()) + " | status=" + o.getStatus());
                        }
                    }
                    break;
                case "4":
                    System.out.print("Id: ");
                    int userId4 = Integer.parseInt(sc.nextLine().trim());
                    User u4 = userService.findById(userId4);
                    if (u4 == null || !"CUSTOMER".equals(u4.getRole())) {
                        System.out.println("Không tìm thấy customer với Id=" + userId4);
                        break;
                    }

                    try {
                        System.out.print("Tên mới (Enter để giữ): ");
                        String name = sc.nextLine().trim();
                        if (name.isBlank()) name = u4.getName();

                        System.out.print("SĐT mới: ");
                        String phone = sc.nextLine().trim();
                        if (phone.isBlank()) phone = u4.getPhone();

                        System.out.print("Địa chỉ mới: ");
                        String address = sc.nextLine().trim();
                        if (address.isBlank()) address = u4.getAddress();

                        ValidationUtil.validateNotBlank(name, "Tên");
                        ValidationUtil.validatePhone(phone);

                        userService.updateProfile(userId4, name, phone, address);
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
