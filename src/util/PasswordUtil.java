package util;

public final class PasswordUtil {
    private PasswordUtil() {
    }

    public static String hashPassword(String plainPassword) {
        return PasswordUtils.hashPassword(plainPassword);
    }

    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        return PasswordUtils.verifyPassword(plainPassword, hashedPassword);
    }
}

