package util;

import java.util.regex.Pattern;

public final class ValidationUtil {
    private ValidationUtil() {
    }

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    public static void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " không được rỗng");
        }
    }

    /**
     * Email phải có ký tự @ và dạng cơ bản (có phần trước/sau @).
     */
    public static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email không được rỗng");
        }
        String e = email.trim();
        if (!e.contains("@")) {
            throw new IllegalArgumentException("Email phải chứa ký tự @");
        }
        int at = e.indexOf('@');
        if (at <= 0 || at >= e.length() - 1) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }
        if (!EMAIL_PATTERN.matcher(e).matches()) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }
    }

    /**
     * Số điện thoại: chỉ lấy chữ số, phải đúng 10 chữ số.
     */
    public static void validatePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Số điện thoại không được rỗng");
        }
        String digits = phone.replaceAll("\\D", "");
        if (digits.length() != 10) {
            throw new IllegalArgumentException("Số điện thoại phải gồm đúng 10 chữ số");
        }
    }

    public static void validatePositivePrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Giá phải lớn hơn 0");
        }
    }

    public static void validatePositiveStock(int stock) {
        if (stock <= 0) {
            throw new IllegalArgumentException("Số lượng tồn kho phải lớn hơn 0");
        }
    }

    public static void validatePassword(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Mật khẩu không được rỗng");
        }
        if (plainPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải từ 6 ký tự trở lên");
        }
    }

    public static void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng phải > 0");
        }
    }

    public static void validateStockAvailable(int stock) {
        // For đặt hàng nếu kho = 0 (hoặc âm) thì không cho phép
        if (stock <= 0) {
            throw new IllegalArgumentException("Sản phẩm hiện đã hết hàng");
        }
    }
}

