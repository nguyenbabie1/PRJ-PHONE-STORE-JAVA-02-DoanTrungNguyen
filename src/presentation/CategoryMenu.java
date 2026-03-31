package presentation;

import model.Category;
import model.User;
import service.CategoryService;
import util.Constants;

import java.util.List;
import java.util.Scanner;

public class CategoryMenu {
    private final CategoryService categoryService = new CategoryService();

    public void run(Scanner sc, User currentUser) {
        boolean isAdmin = currentUser != null && Constants.ROLE_ADMIN.equals(currentUser.getRole());

        while (true) {
            System.out.println("===== DANH MỤC =====");
            System.out.println("1. Xem danh sách");
            if (isAdmin) {
                System.out.println("2. Thêm danh mục");
                System.out.println("3. Sửa danh mục");
                System.out.println("4. Xóa danh mục");
            }
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    List<Category> list = categoryService.listAll();
                    for (Category c : list) {
                        System.out.println(c.getId() + " - " + c.getName());
                    }
                    break;
                case "2":
                    if (!isAdmin) {
                        System.out.println("Chỉ Admin được thao tác.");
                        break;
                    }
                    System.out.print("Tên danh mục: ");
                    String name = sc.nextLine();
                    Category c = new Category();
                    c.setName(name.trim());
                    categoryService.add(c);
                    System.out.println("Thêm thành công.");
                    break;
                case "3":
                    if (!isAdmin) {
                        System.out.println("Chỉ Admin được thao tác.");
                        break;
                    }
                    System.out.print("Id danh mục: ");
                    int id = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Tên danh mục mới: ");
                    String nameUp = sc.nextLine();
                    Category cUp = new Category();
                    cUp.setId(id);
                    cUp.setName(nameUp.trim());
                    categoryService.update(cUp);
                    System.out.println("Cập nhật thành công.");
                    break;
                case "4":
                    if (!isAdmin) {
                        System.out.println("Chỉ Admin được thao tác.");
                        break;
                    }
                    System.out.print("Id danh mục cần xóa: ");
                    int idDel = Integer.parseInt(sc.nextLine().trim());
                    categoryService.delete(idDel);
                    System.out.println("Xóa thành công.");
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
