public final class MoneyUtils {
    public static long parseToCents(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Null amount");
        }

        // Handles PDF examples like "- 12, 40" while keeping strict comma + 2-digit checks
        String s = raw.trim().replaceAll("\\s+", "");
        boolean negative = false;
        if (s.startsWith("-")) {
            negative = true;
            s = s.substring(1);
        }

        int commaIndex = s.indexOf(',');
        if (commaIndex <= 0 || s.indexOf(',', commaIndex + 1) != -1) {
            throw new IllegalArgumentException("μη έγκυρο ποσό: " + raw);
        }

        String eurosPart = s.substring(0, commaIndex);
        String centsPart = s.substring(commaIndex + 1);

        if (centsPart.length() != 2 || !isAllDigits(eurosPart) || !isAllDigits(centsPart)) {
            throw new IllegalArgumentException("μη έγκυρο ποσό: " + raw);
        }

        long euros = Long.parseLong(eurosPart);
        long cents = Long.parseLong(centsPart);
        long totalCents = euros * 100L + cents;

        return negative ? -totalCents : totalCents;
    }

    private static boolean isAllDigits(String text) {
        if (text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public static String formatCents(long amountCents) {
        boolean negative = amountCents < 0;
        long abs = Math.abs(amountCents);
        long euros = abs / 100;
        long cents = abs % 100;
        return String.format("%s%d,%02d", negative ? "-" : "", euros, cents);
    }
}