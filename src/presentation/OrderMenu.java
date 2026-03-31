package presentation;

import model.Order;
import model.OrderDetail;
import model.Product;
import model.TopSeller;
import model.User;
import service.OrderService;
import service.ProductService;
import util.Constants;
import util.MoneyFormat;
import util.ValidationUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class OrderMenu {
    private static final int PAGE_SIZE = ConsoleBrowseUtil.DEFAULT_PAGE_SIZE;

    private final ProductService productService = new ProductService();
    private final OrderService orderService = new OrderService();

    public void run(Scanner sc, User currentUser) {
        if (currentUser == null) {
            System.out.println("Bạn chưa đăng nhập.");
            return;
        }

        boolean isAdmin = Constants.ROLE_ADMIN.equals(currentUser.getRole());

        if (isAdmin) {
            runAdmin(sc);
        } else {
            runCustomer(sc, currentUser);
        }
    }

    private void runCustomer(Scanner sc, User currentUser) {
        Map<Integer, Integer> cart = new LinkedHashMap<>();

        while (true) {
            System.out.println("===== ĐƠN HÀNG / GIỎ HÀNG =====");
            System.out.println("1. Xem sản phẩm còn hàng ");
            System.out.println("2. Thêm vào giỏ hàng (kiểm tra tồn kho & tổng SL trong giỏ)");
            System.out.println("3. Xem giỏ hàng");
            System.out.println("4. Xác nhận đặt hàng");
            System.out.println("5. Lịch sử đơn hàng & trạng thái");
            System.out.println("6. Chi tiết đơn hàng");
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    browseCustomerProductsFiltered(sc);
                    break;
                case "2":
                    addToCartWithStockCheck(sc, cart);
                    break;
                case "3":
                    printCartDetails(cart);
                    break;
                case "4":
                    if (cart.isEmpty()) {
                        System.out.println("Giỏ hàng trống.");
                        break;
                    }
                    System.out.println();
                    System.out.println(">>>>>>>>>>>>>>>>>>>>  XEM LẠI ĐƠN TRƯỚC KHI ĐẶT  <<<<<<<<<<<<<<<<<<<<");
                    printCartDetails(cart);
                    System.out.print("Xác nhận đặt hàng? (Y/N): ");
                    if (!"y".equalsIgnoreCase(sc.nextLine().trim())) {
                        System.out.println("Đã hủy.");
                        break;
                    }
                    try {
                        int orderId = orderService.placeOrder(currentUser.getId(), cart);
                        cart.clear();
                        // Lấy lại thời gian tạo đơn vừa được DB ghi (created_at)
                        Order createdOrder = null;
                        List<Order> myOrders = orderService.listOrdersByUserId(currentUser.getId());
                        if (myOrders != null) {
                            for (Order o : myOrders) {
                                if (o.getId() == orderId) {
                                    createdOrder = o;
                                    break;
                                }
                            }
                        }

                        java.sql.Timestamp createdAt = createdOrder != null ? createdOrder.getCreatedAt() : null;
                        java.time.Instant now = java.time.Instant.now();
                        java.time.Instant createdInstant = createdAt != null ? createdAt.toInstant() : now;
                        java.time.Duration elapsed = java.time.Duration.between(createdInstant, now);

                        System.out.println();
                        System.out.println("Đặt hàng thành công. OrderId=" + orderId + " (PENDING, đã trừ kho).");
                        System.out.println();
                        printOrderDetailsBox(orderId, createdAt, elapsed);
                    } catch (RuntimeException e) {
                        System.out.println("Đặt hàng thất bại: " + e.getMessage());
                    }
                    break;
                case "5":
                    List<Order> orders = orderService.listOrdersByUserId(currentUser.getId());
                    if (orders == null || orders.isEmpty()) {
                        System.out.println("(Chưa có đơn nào)");
                    } else {
                        ConsoleBrowseUtil.browseOrdersPaged(sc, orders, PAGE_SIZE);
                    }
                    break;
                case "6":
                    System.out.print("Nhập Id: ");
                    int orderId;
                    try {
                        orderId = Integer.parseInt(sc.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Id không hợp lệ.");
                        break;
                    }

                    List<Order> myOrders = orderService.listOrdersByUserId(currentUser.getId());
                    boolean found = false;
                    if (myOrders != null) {
                        for (Order o : myOrders) {
                            if (o.getId() == orderId) {
                                found = true;
                                break;
                            }
                        }
                    }
                    if (!found) {
                        System.out.println("Không tìm thấy đơn của bạn với OrderId=" + orderId);
                        break;
                    }

                    List<OrderDetail> details = orderService.listOrderDetails(orderId);
                    if (details == null || details.isEmpty()) {
                        System.out.println("(Đơn chưa có chi tiết)");
                    } else {
                        System.out.println();
                        System.out.println("======================================================================");
                        System.out.println("  Chi tiết đơn #" + orderId);
                        System.out.println("======================================================================");
                        int di = 1;
                        for (OrderDetail d : details) {
                            System.out.println();
                            System.out.println("  --- Dòng " + di + " ---");
                            System.out.println("  Mã SP     : " + d.getProductId());
                            System.out.println("  Tên SP    : " + safe(d.getProductName()));
                            System.out.println("  Số lượng  : " + d.getQuantity());
                            System.out.println("  Đơn giá   : " + MoneyFormat.vnd(d.getPrice()));
                            System.out.println("  Thành tiền: " + MoneyFormat.vnd(d.getPrice() * d.getQuantity()));
                            di++;
                        }
                        System.out.println();
                        System.out.println("======================================================================");
                        System.out.println();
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

    private void browseCustomerProductsFiltered(Scanner sc) {
        try {
            System.out.println("Lọc (Enter = bỏ qua):");
            System.out.print("Hãng: ");
            String brandLine = sc.nextLine().trim();
            String brand = brandLine.isEmpty() ? null : brandLine;

            System.out.print("Giá tối thiểu: ");
            String minLine = sc.nextLine().trim();
            Double min = minLine.isEmpty() ? null : Double.parseDouble(minLine);

            System.out.print("Giá tối đa: ");
            String maxLine = sc.nextLine().trim();
            Double max = maxLine.isEmpty() ? null : Double.parseDouble(maxLine);

            if (min != null && max != null && min > max) {
                System.out.println("Giá tối thiểu phải <= giá tối đa.");
                return;
            }
            List<Product> list = productService.listAvailableFiltered(brand, min, max);
            ConsoleBrowseUtil.browseProductsPaged(sc, list, PAGE_SIZE);
        } catch (NumberFormatException e) {
            System.out.println("Giá không hợp lệ.");
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private void addToCartWithStockCheck(Scanner sc, Map<Integer, Integer> cart) {
        System.out.print("Id: ");
        int productId;
        try {
            productId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Id không hợp lệ.");
            return;
        }

        System.out.print("Số lượng: ");
        int qty;
        try {
            qty = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Số lượng không hợp lệ.");
            return;
        }
        try {
            ValidationUtil.validateQuantity(qty);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return;
        }

        Product p = productService.findById(productId);
        if (p == null) {
            System.out.println("Không tìm thấy sản phẩm.");
            return;
        }
        if (p.getStock() <= 0) {
            System.out.println("Sản phẩm hiện đã hết hàng (stock=0).");
            return;
        }
        int already = cart.getOrDefault(productId, 0);
        if (already + qty > p.getStock()) {
            System.out.println("Không đủ tồn kho. Đang có trong giỏ: " + already + ", tồn kho: " + p.getStock());
            return;
        }
        cart.put(productId, already + qty);
        System.out.println("Đã thêm vào giỏ.");
    }

    private void runAdmin(Scanner sc) {
        while (true) {
            System.out.println("===== ADMIN - ĐƠN HÀNG =====");
            System.out.println("1. Xem toàn bộ đơn hàng (phân trang)");
            System.out.println("2. Xem đơn chờ xử lý (PENDING)");
            System.out.println("3. Cập nhật trạng thái (Duyệt / Giao / Hủy)");
            System.out.println("4. Báo cáo doanh thu (DELIVERED)");
            System.out.println("5. Top 5 bán chạy tháng");
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    List<Order> all = orderService.listAllOrders();
                    ConsoleBrowseUtil.browseOrdersPaged(sc, all, PAGE_SIZE);
                    break;
                case "2":
                    List<Order> orders = orderService.listAllOrders();
                    if (orders == null || orders.isEmpty()) {
                        System.out.println("(Trống)");
                    } else {
                        boolean hasPending = false;
                        for (Order o : orders) {
                            if (Constants.ORDER_STATUS_PENDING.equals(o.getStatus())) {
                                hasPending = true;
                                ConsoleBrowseUtil.printOrderLine(o);
                            }
                        }
                        if (!hasPending) {
                            System.out.println("(Không có đơn PENDING)");
                        }
                    }
                    break;
                case "3":
                    System.out.print("Id: ");
                    int oid;
                    try {
                        oid = Integer.parseInt(sc.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Id không hợp lệ.");
                        break;
                    }

                    System.out.println("1) Đang giao (SHIPPING) — từ PENDING");
                    System.out.println("2) Đã giao (DELIVERED) — từ SHIPPING");
                    System.out.println("3) Hủy đơn (CANCELLED) — từ PENDING hoặc SHIPPING");
                    System.out.print("Chọn: ");
                    String s = sc.nextLine().trim();
                    String status = null;
                    switch (s) {
                        case "1":
                            status = Constants.ORDER_STATUS_SHIPPING;
                            break;
                        case "2":
                            status = Constants.ORDER_STATUS_DELIVERED;
                            break;
                        case "3":
                            status = Constants.ORDER_STATUS_CANCELLED;
                            break;
                        default:
                            System.out.println("Lựa chọn không hợp lệ.");
                            break;
                    }
                    if (status != null) {
                        try {
                            orderService.updateStatus(oid, status);
                            System.out.println("Cập nhật thành công.");
                        } catch (RuntimeException e) {
                            System.out.println("Cập nhật thất bại: " + e.getMessage());
                        }
                    }
                    break;
                case "4":
                    double month = orderService.revenueDeliveredThisMonth();
                    double allRev = orderService.revenueDeliveredAllTime();
                    System.out.println("Doanh thu tháng (DELIVERED): " + MoneyFormat.vnd(month));
                    System.out.println("Doanh thu toàn thời gian (DELIVERED): " + MoneyFormat.vnd(allRev));
                    break;
                case "5":
                    List<TopSeller> top = orderService.top5BestSellersThisMonth();
                    if (top == null || top.isEmpty()) {
                        System.out.println("(Chưa có dữ liệu)");
                    } else {
                        System.out.println("Top 5 bán chạy nhất tháng:");
                        for (TopSeller t : top) {
                            System.out.println(t.getProductId() + " | " + t.getProductName() + " | sold=" + t.getTotalQuantity());
                        }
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

    private String formatElapsed(java.time.Duration d) {
        if (d == null) return "";
        long seconds = d.getSeconds();
        if (seconds < 0) seconds = 0;
        if (seconds < 60) return seconds + " giây";
        long minutes = seconds / 60;
        if (minutes < 60) return minutes + " phút";
        long hours = minutes / 60;
        if (hours < 24) return hours + " giờ";
        long days = hours / 24;
        return days + " ngày";
    }

    private void printOrderDetailsBox(int orderId, java.sql.Timestamp createdAt, java.time.Duration elapsed) {
        List<OrderDetail> details = orderService.listOrderDetails(orderId);
        if (details == null || details.isEmpty()) {
            System.out.println("(Đơn chưa có chi tiết)");
            return;
        }

        System.out.println();
        System.out.println("======================================================================");
        System.out.println("  Chi tiết đơn #" + orderId);
        if (createdAt != null) {
            System.out.println("  Thời gian đặt hàng: " + createdAt);
        } else {
            System.out.println("  Thời gian đặt hàng: (không lấy được)");
        }
        System.out.println("  Đã đặt cách đây     : " + formatElapsed(elapsed));
        System.out.println("======================================================================");

        int di = 1;
        for (OrderDetail d : details) {
            System.out.println();
            System.out.println("  --- Dòng " + di + " ---");
            System.out.println("  Mã SP     : " + d.getProductId());
            System.out.println("  Tên SP    : " + safe(d.getProductName()));
            System.out.println("  Số lượng  : " + d.getQuantity());
            System.out.println("  Đơn giá    : " + MoneyFormat.vnd(d.getPrice()));
            System.out.println("  Thành tiền : " + MoneyFormat.vnd(d.getPrice() * d.getQuantity()));
            di++;
        }

        System.out.println();
        System.out.println("======================================================================");
        System.out.println();
    }


    private void printCartDetails(Map<Integer, Integer> cart) {
        if (cart == null || cart.isEmpty()) {
            System.out.println("(Giỏ trống)");
            return;
        }
        final String bar = "======================================================================";
        System.out.println();
        System.out.println(bar);
        System.out.println("                          G I Ỏ   H À N G");
        System.out.println(bar);
        System.out.println();

        double sum = 0;
        int idx = 1;
        for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
            int productId = e.getKey();
            int qty = e.getValue();
            Product p = productService.findById(productId);
            if (p == null) {
                System.out.println("  ┌─ Mục " + idx + " ─────────────────────────────────────────────────────────");
                System.out.println("  │  [Mã " + productId + "] — không tìm thấy sản phẩm");
                System.out.println("  │  Số lượng trong giỏ: " + qty);
                System.out.println("  └──────────────────────────────────────────────────────────────────────");
                System.out.println();
                idx++;
                continue;
            }
            double lineTotal = p.getPrice() * qty;
            sum += lineTotal;
            System.out.println("  ┌─ Mục " + idx + " ─────────────────────────────────────────────────────────");
            System.out.println("  │  Tên máy   : " + safe(p.getName()));
            System.out.println("  │  Mã SP     : " + productId);
            System.out.println("  │  Hãng      : " + safe(p.getBrand()));
            System.out.println("  │  Dung lượng: " + safe(p.getStorage()));
            System.out.println("  │  Màu       : " + safe(p.getColor()));
            System.out.printf("  │  Đơn giá   : %,.0f VNĐ%n", p.getPrice());
            System.out.println("  │  Số lượng  : " + qty);
            System.out.printf("  │  Thành tiền: %,.0f VNĐ%n", lineTotal);
            System.out.println("  │  Tồn kho   : " + p.getStock());
            System.out.println("  └──────────────────────────────────────────────────────────────────────");
            System.out.println();
            idx++;
        }

        System.out.println(bar);
        System.out.printf("  TỔNG TẠM TÍNH: %,.0f VNĐ%n", sum);
        System.out.println(bar);
        System.out.println();
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
