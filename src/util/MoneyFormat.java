package util;

public final class MoneyFormat {
    private MoneyFormat() {
    }

    public static String vnd(double amount) {
        return String.format("%,.0f VNĐ", amount);
    }
}
