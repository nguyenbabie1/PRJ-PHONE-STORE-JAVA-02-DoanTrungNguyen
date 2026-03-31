package presentation;

import model.Order;
import model.Product;
import util.MoneyFormat;

import java.util.List;
import java.util.Scanner;

public final class ConsoleBrowseUtil {
    public static final int DEFAULT_PAGE_SIZE = 5;

    private ConsoleBrowseUtil() {
    }

    public static void printProductFull(Product p) {
        System.out.println("  . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .");
        System.out.println("  ID        : " + p.getId());
        System.out.println("  Tên       : " + nullSafe(p.getName()));
        System.out.println("  Hãng      : " + nullSafe(p.getBrand()));
        System.out.println("  Dung lượng: " + nullSafe(p.getStorage()));
        System.out.println("  Màu       : " + nullSafe(p.getColor()));
        System.out.println("  Giá       : " + MoneyFormat.vnd(p.getPrice()));
        System.out.println("  Kho       : " + p.getStock());
        System.out.println("  Danh mục  : " + p.getCategoryId());
        String desc = p.getDescription();
        if (desc != null && !desc.isBlank()) {
            System.out.println("  Mô tả     : " + desc);
        }
        System.out.println();
    }

    public static void browseProductsPaged(Scanner sc, List<Product> list) {
        browseProductsPaged(sc, list, DEFAULT_PAGE_SIZE);
    }

    public static void browseProductsPaged(Scanner sc, List<Product> list, int pageSize) {
        if (list == null || list.isEmpty()) {
            System.out.println("(Trống)");
            return;
        }
        int n = list.size();
        int totalPages = Math.max(1, (n + pageSize - 1) / pageSize);
        int page = 0;
        while (true) {
            System.out.println();
            System.out.println("---------- Trang " + (page + 1) + "/" + totalPages + " — tổng " + n + " sản phẩm ----------");
            System.out.println();
            int from = page * pageSize;
            int to = Math.min(from + pageSize, n);
            for (int i = from; i < to; i++) {
                printProductFull(list.get(i));
            }
            System.out.println("---------------------------------------------------------------------");
            System.out.print("[n] Trang sau | [p] Trang trước | [q] Thoát: ");
            String cmd = sc.nextLine().trim().toLowerCase();
            if ("q".equals(cmd)) {
                break;
            }
            if ("n".equals(cmd)) {
                if (page < totalPages - 1) {
                    page++;
                }
            } else if ("p".equals(cmd)) {
                if (page > 0) {
                    page--;
                }
            }
        }
    }

    public static void printOrderLine(Order o) {
        System.out.println("  . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . .");
        System.out.println("  Mã đơn    : " + o.getId());
        System.out.println("  Khách     : " + o.getUserId());
        System.out.println("  Tổng tiền : " + MoneyFormat.vnd(o.getTotalPrice()));
        System.out.println("  Trạng thái: " + o.getStatus());
        if (o.getCreatedAt() != null) {
            System.out.println("  Thời gian : " + o.getCreatedAt());
        }
        System.out.println();
    }

    public static void browseOrdersPaged(Scanner sc, List<Order> list) {
        browseOrdersPaged(sc, list, DEFAULT_PAGE_SIZE);
    }

    public static void browseOrdersPaged(Scanner sc, List<Order> list, int pageSize) {
        if (list == null || list.isEmpty()) {
            System.out.println("(Trống)");
            return;
        }
        int n = list.size();
        int totalPages = Math.max(1, (n + pageSize - 1) / pageSize);
        int page = 0;
        while (true) {
            System.out.println();
            System.out.println("---------- Trang " + (page + 1) + "/" + totalPages + " — tổng " + n + " đơn ----------");
            System.out.println();
            int from = page * pageSize;
            int to = Math.min(from + pageSize, n);
            for (int i = from; i < to; i++) {
                printOrderLine(list.get(i));
            }
            System.out.println("---------------------------------------------------------------------");
            System.out.print("[n] Trang sau | [p] Trang trước | [q] Thoát: ");
            String cmd = sc.nextLine().trim().toLowerCase();
            if ("q".equals(cmd)) {
                break;
            }
            if ("n".equals(cmd)) {
                if (page < totalPages - 1) {
                    page++;
                }
            } else if ("p".equals(cmd)) {
                if (page > 0) {
                    page--;
                }
            }
        }
    }

    private static String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
