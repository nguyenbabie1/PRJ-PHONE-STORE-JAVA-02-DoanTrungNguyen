package util;

import java.lang.reflect.Method;

public final class PasswordUtils {
    private static final String BCrypt_CLASS = "org.mindrot.jbcrypt.BCrypt";

    private PasswordUtils() {
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password không được rỗng");
        }

        try {
            Class<?> bcrypt = Class.forName(BCrypt_CLASS);

            Method gensalt = bcrypt.getMethod("gensalt");
            String salt = (String) gensalt.invoke(null);

            Method hashpw = bcrypt.getMethod("hashpw", String.class, String.class);
            return (String) hashpw.invoke(null, plainPassword, salt);
        } catch (ClassNotFoundException e) {
            // Dùng reflection để dự án compile được ngay cả khi chưa add jar BCrypt.
            // Khi chạy thật, cần thêm thư viện org.mindrot.jbcrypt (BCrypt).
            throw new IllegalStateException(
                    "Thiếu BCrypt library: " + BCrypt_CLASS + ". Hãy thêm jar jBCrypt vào classpath.",
                    e
            );
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Không thể hash password bằng BCrypt", e);
        }
    }

    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) return false;

        try {
            Class<?> bcrypt = Class.forName(BCrypt_CLASS);
            Method checkpw = bcrypt.getMethod("checkpw", String.class, String.class);
            return (boolean) checkpw.invoke(null, plainPassword, hashedPassword);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "Thiếu BCrypt library: " + BCrypt_CLASS + ". Hãy thêm jar jBCrypt vào classpath.",
                    e
            );
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Không thể verify password bằng BCrypt", e);
        }
    }
}

