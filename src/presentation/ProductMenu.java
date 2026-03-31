package presentation;

import model.Category;
import model.Product;
import model.User;
import service.CategoryService;
import service.ProductService;
import util.Constants;
import util.ValidationUtil;

import java.util.List;
import java.util.Scanner;

public class ProductMenu {
    private static final int PAGE_SIZE = ConsoleBrowseUtil.DEFAULT_PAGE_SIZE;

    private final ProductService productService = new ProductService();
    private final CategoryService categoryService = new CategoryService();

    public void run(Scanner sc, User currentUser) {
        boolean isAdmin = currentUser != null && Constants.ROLE_ADMIN.equals(currentUser.getRole());

        while (true) {
            System.out.println("===== SẢN PHẨM =====");
            if (isAdmin) {
                System.out.println("1. Danh sách đầy đủ ");
                System.out.println("2. Sản phẩm còn hàng ");
                System.out.println("3. Tìm theo tên — tương đối ");
                System.out.println("4. Sắp xếp giá tăng dần ");
                System.out.println("5. Sắp xếp giá giảm dần");
                System.out.println("6. Thêm sản phẩm ");
                System.out.println("7. Sửa sản phẩm ");
                System.out.println("8. Xóa sản phẩm (xác nhận Y/N)");
            } else {
                System.out.println("1. Danh sách còn hàng — lọc hãng / giá");
                System.out.println("2. Tìm theo tên — tương đối ");
                System.out.println("3. Sắp xếp giá tăng dần — còn hàng ");
                System.out.println("4. Sắp xếp giá giảm dần — còn hàng ");
            }
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    if (isAdmin) {
                        ConsoleBrowseUtil.browseProductsPaged(sc, productService.listAll(), PAGE_SIZE);
                    } else {
                        runCustomerFilterBrowse(sc);
                    }
                    break;
                case "2":
                    if (isAdmin) {
                        ConsoleBrowseUtil.browseProductsPaged(sc, productService.listAvailableProducts(), PAGE_SIZE);
                    } else {
                        System.out.print("Từ khóa tên: ");
                        String keyword = sc.nextLine();
                        List<Product> found = productService.searchByNameFiltered(keyword, true);
                        ConsoleBrowseUtil.browseProductsPaged(sc, found, PAGE_SIZE);
                    }
                    break;
                case "3":
                    if (isAdmin) {
                        System.out.print("Từ khóa tên: ");
                        String keyword = sc.nextLine();
                        List<Product> found = productService.searchByName(keyword);
                        ConsoleBrowseUtil.browseProductsPaged(sc, found, PAGE_SIZE);
                    } else {
                        ConsoleBrowseUtil.browseProductsPaged(sc, productService.listAvailableOrderByPrice(true), PAGE_SIZE);
                    }
                    break;
                case "4":
                    if (isAdmin) {
                        ConsoleBrowseUtil.browseProductsPaged(sc, productService.listAllOrderByPrice(true), PAGE_SIZE);
                    } else {
                        ConsoleBrowseUtil.browseProductsPaged(sc, productService.listAvailableOrderByPrice(false), PAGE_SIZE);
                    }
                    break;
                case "5":
                    if (isAdmin) {
                        ConsoleBrowseUtil.browseProductsPaged(sc, productService.listAllOrderByPrice(false), PAGE_SIZE);
                    } else {
                        System.out.println("Lựa chọn không hợp lệ.");
                    }
                    break;
                case "6":
                    if (!isAdmin) {
                        System.out.println("Lựa chọn không hợp lệ.");
                        break;
                    }
                    addProductWithRetry(sc);
                    break;
                case "7":
                    if (!isAdmin) {
                        System.out.println("Lựa chọn không hợp lệ.");
                        break;
                    }
                    editProduct(sc);
                    break;
                case "8":
                    if (!isAdmin) {
                        System.out.println("Lựa chọn không hợp lệ.");
                        break;
                    }
                    deleteProductWithConfirm(sc);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    break;
            }
        }
    }

    private void runCustomerFilterBrowse(Scanner sc) {
        try {
            System.out.println("Lọc (Enter = bỏ qua mục đó):");
            System.out.print("Hãng (VD: iPhone): ");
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

    private void addProductWithRetry(Scanner sc) {
        while (true) {
            try {
                Product p = readProductInput(sc, null);
                productService.add(p);
                System.out.println("Thêm sản phẩm thành công.");
                return;
            } catch (RuntimeException e) {
                System.out.println("Lỗi: " + e.getMessage());
                System.out.print("Nhập lại? (Y/N): ");
                if (!"y".equalsIgnoreCase(sc.nextLine().trim())) {
                    return;
                }
            }
        }
    }

    private void editProduct(Scanner sc) {
        System.out.print("Id sản phẩm cần sửa: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Id không hợp lệ.");
            return;
        }
        Product existing = productService.findById(id);
        if (existing == null) {
            System.out.println("Không tìm thấy sản phẩm.");
            return;
        }
        System.out.println("--- Thông tin hiện tại (ID không đổi) ---");
        ConsoleBrowseUtil.printProductFull(existing);
        System.out.println("--- Nhập thông tin mới ---");
        while (true) {
            try {
                Product updated = readProductInput(sc, existing);
                updated.setId(existing.getId());
                productService.update(updated);
                System.out.println("Cập nhật thành công.");
                return;
            } catch (RuntimeException e) {
                System.out.println("Lỗi: " + e.getMessage());
                System.out.print("Nhập lại? (Y/N): ");
                if (!"y".equalsIgnoreCase(sc.nextLine().trim())) {
                    return;
                }
            }
        }
    }

    private void deleteProductWithConfirm(Scanner sc) {
        System.out.print("Id sản phẩm cần xóa: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Id không hợp lệ.");
            return;
        }
        Product p = productService.findById(id);
        if (p == null) {
            System.out.println("Không tìm thấy sản phẩm.");
            return;
        }
        ConsoleBrowseUtil.printProductFull(p);
        System.out.print("Xác nhận XÓA sản phẩm này? (Y/N): ");
        String yn = sc.nextLine().trim();
        if (!"y".equalsIgnoreCase(yn)) {
            System.out.println("Đã hủy.");
            return;
        }
        try {
            productService.delete(id);
            System.out.println("Xóa thành công.");
        } catch (RuntimeException e) {
            System.out.println("Xóa thất bại: " + e.getMessage());
        }
    }

    private Product readProductInput(Scanner sc, Product base) {
        Product p = new Product();
        if (base != null) {
            p.setId(base.getId());
        }

        System.out.print("Tên: ");
        p.setName(sc.nextLine().trim());
        System.out.print("Hãng: ");
        p.setBrand(sc.nextLine().trim());
        System.out.print("Dung lượng: ");
        p.setStorage(sc.nextLine().trim());
        System.out.print("Màu sắc: ");
        p.setColor(sc.nextLine().trim());
        System.out.print("Giá (>0): ");
        try {
            p.setPrice(Double.parseDouble(sc.nextLine().trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Giá không hợp lệ");
        }
        System.out.print("Số lượng kho: ");
        try {
            p.setStock(Integer.parseInt(sc.nextLine().trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Số lượng kho không hợp lệ");
        }
        System.out.print("Mô tả: ");
        p.setDescription(sc.nextLine().trim());

        try {
            List<Category> cats = categoryService.listAll();
            if (cats != null && !cats.isEmpty()) {
                System.out.println("Danh mục hiện có:");
                for (Category c : cats) {
                    System.out.println(" - " + c.getId() + ": " + c.getName());
                }
            }
        } catch (RuntimeException ignored) {
        }

        System.out.print("Id: ");
        try {
            p.setCategoryId(Integer.parseInt(sc.nextLine().trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Id không hợp lệ");
        }

        if (base == null) {
            ValidationUtil.validatePositivePrice(p.getPrice());
            ValidationUtil.validatePositiveStock(p.getStock());
        }
        return p;
    }
}
