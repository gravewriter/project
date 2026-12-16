public final class MoneyUtils {
    // Κλαση που μετατρεπει τα ευρω σε λεπτα, αφου δεχτει το ποσο τον ευρω σε τυπο string απο το αρχειο .csv
    public static long parseToCents(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Null amount"); // πειρπωση που δεν υπαρχει καποιο ποσο στο αρχειο
        }

        String s = raw.trim(); // το τριμμαρουμε για να μην υπαρχουν κενα
        boolean negative = false;
        if (s.startsWith("-")) {
            negative = true;
            s = s.substring(1); // περιπτωση που το ποσο ειναι αρνητικο
        }

        int commaIndex = s.indexOf(',');
        if (commaIndex <= 0 || s.indexOf(',', commaIndex + 1) != -1) {
            throw new IllegalArgumentException("Illegal amount representation " + raw);
        }

        String eurosPart = s.substring(0, commaIndex);
        String centsPart = s.substring(commaIndex + 1);

        if (centsPart.length() != 2 || !isAllDigits(eurosPart) || !isAllDigits(centsPart)) {
            throw new IllegalArgumentException("Illegal amount representation: " + raw);
        }
        // Πραξεις για να γινουν τα ευρο, λεπτα
        long euros = Long.parseLong(eurosPart);
        long cents = Long.parseLong(centsPart);
        long totalCents = euros * 100L + cents;

        return negative ? -totalCents : totalCents;
    }

    private static boolean isAllDigits(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return !text.isEmpty();
    }

    public static String formatCents(long amountCents) {
        boolean negative = amountCents < 0;
        long abs = Math.abs(amountCents);
        long euros = abs / 100;
        long cents = abs % 100;
        return String.format("%s%d,%02d", negative ? "-" : "", euros, cents);
    }
}
