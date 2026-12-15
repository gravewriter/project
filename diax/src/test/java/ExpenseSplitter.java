import java.util.List;

public class ExpenseSplitter {

    // Μοιράζει ένα έξοδο στα διαμερίσματα (με τη σειρά του flats.csv) και επιστρέφει τα μερίδια σε λεπτά
    public static long[] allocateExpense(Expense expense, List<Flat> flats) {
        int n = flats.size();
        long[] shares = new long[n];
        int[] weights = new int[n];
        long totalWeight = 0;

        // 1. Υπολογισμός βαρών μέσω του Strategy (πολυμορφικά)
        AllocationStrategy strategy = expense.getAllocationStrategy();
        for ( int i  = 0; i < n; i++) {
            weights[i] = strategy.getWeight(flats.get(i));
            totalWeight += weights[i];
        }

        if (totalWeight == 0) {
            return shares;
        }

        long amount = expense.getPaymentAmountInCents();
        boolean negative = amount < 0;
        long absAmount = Math.abs(amount);

        // 2. Ακέραια μερίδια (προς τα κάτω) και υπόλοιπα διαίρεσης
        long[] remainders = new long[n];
        long allocatedSum = 0;

        for (int i = 0; i < n; i++) {
            if (weights[i] == 0) {
                shares[i] = 0;
                remainders[i] = -1;
            } else {
                long product = absAmount * weights[i];
                shares[i] = product / totalWeight;
                remainders[i] = product % totalWeight;
                allocatedSum += shares[i];
            }
        }

        // 3. Μοίρασμα των λεπτών που περισσεύουν ένα-ένα στα μεγαλύτερα υπόλοιπα
        long leftover = absAmount - allocatedSum;
        for (long step = 0; step < leftover; step++) {
            int bestIndex = -1;
            long maxRemainder = -1;

            for (int i = 0; i < n; i++) {
                // Αυστηρά '>' ώστε σε ισοπαλία να προηγείται το πρώτο στο flats.csv
                if (remainders[i] > maxRemainder) {
                    maxRemainder = remainders[i];
                    bestIndex = i;
                }
            }

            if (bestIndex != -1) {
                shares[bestIndex]++;
                remainders[bestIndex] = -1;
            }
        }

        // 4. Επαναφορά προσήμου αν το έξοδο ήταν αρνητικό (π.χ. επιστροφή)
        if (negative) {
            for (int i = 0; i < n; i++) {
                if (shares[i] != 0) {
                    shares[i] = -shares[i];
                }
            }
        }

        return shares;
    }

    // Υπολογίζει και τυπώνει τον πίνακα κατανομής του μήνα
    public static void printSplitTable(List<Flat> flats, List<Expense> expenses) {
        int n = flats.size();
        // Στήλες: 0=ΓΕΝΙΚΑ, 1=ΑΝΕΛΚ., 2=ΘΕΡΜ., 3=ΙΣΟΠΟΣΑ, 4=ΑΤΟΜΙΚΑ
        long[][] table = new long[n][5];

        for (Expense exp : expenses) {
            long[] shares = allocateExpense(exp, flats);
            int col = exp.getAllocationStrategy().getColumnIndex();

            for (int i = 0; i < n; i++) {
                table[i][col] += shares[i];
            }
        }

        System.out.printf("%-8s %10s %10s %10s %10s %10s %10s%n",
                "ΔΙΑΜ.", "ΓΕΝΙΚΑ", "ΑΝΕΛΚ.", "ΘΕΡΜ.", "ΙΣΟΠΟΣΑ", "ΑΤΟΜΙΚΑ", "ΣΥΝΟΛΟ");

        long[] colTotals = new long[5];
        long grandTotal = 0;

        for (int i = 0; i < n; i++) {
            long rowTotal = 0;
            for (int col = 0; col < 5; col++) {
                rowTotal += table[i][col];
                colTotals[col] += table[i][col];
            }
            grandTotal += rowTotal;

            System.out.printf("%-8s %10s %10s %10s %10s %10s %10s%n",
                    flats.get(i).getId(),
                    MoneyUtils.formatCents(table[i][0]),
                    MoneyUtils.formatCents(table[i][1]),
                    MoneyUtils.formatCents(table[i][2]),
                    MoneyUtils.formatCents(table[i][3]),
                    MoneyUtils.formatCents(table[i][4]),
                    MoneyUtils.formatCents(rowTotal));
        }

        System.out.printf("%-8s %10s %10s %10s %10s %10s %10s%n",
                "ΣΥΝΟΛΟ",
                MoneyUtils.formatCents(colTotals[0]),
                MoneyUtils.formatCents(colTotals[1]),
                MoneyUtils.formatCents(colTotals[2]),
                MoneyUtils.formatCents(colTotals[3]),
                MoneyUtils.formatCents(colTotals[4]),
                MoneyUtils.formatCents(grandTotal));
    }
}
