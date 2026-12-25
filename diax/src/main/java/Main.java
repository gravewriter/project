import java.io.File;
import java.io.FileNotFoundException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Χρήση: java -jar diaxeiristis.jar <dataDir> <check|split|statement|debts> [args...]");
            System.exit(1);
        }

        File dataDir = new File(args[0]);
        String command = args[1];
        List<String> errors = new ArrayList<>();

        File flatsFile = new File(dataDir, "flats.csv");
        File expensesDir = new File(dataDir, "expenses");
        File paymentsFile = findPaymentsFile(dataDir);

        List<Flat> flats = new ArrayList<>();
        try {
            flats = CsvReader.readFlats(flatsFile, "flats.csv", errors);
        } catch (FileNotFoundException e) {
            errors.add("flats.csv: το αρχείο δεν βρέθηκε");
        }

        Set<String> validFlatIds = new HashSet<>();
        for (Flat f : flats) {
            validFlatIds.add(f.getId());
        }

        BillingService billingService = new BillingService();
        if (!flats.isEmpty()) {
            billingService.validateMillesimals(flats, errors);
        }

        List<Expense> allExpenses = CsvReader.readAllExpenses(expensesDir, "expenses", validFlatIds, errors);

        List<Payment> payments = new ArrayList<>();
        if (paymentsFile != null && paymentsFile.exists()) {
            try {
                payments = CsvReader.readPayments(paymentsFile, paymentsFile.getName(), validFlatIds, errors);
            } catch (FileNotFoundException e) {
                errors.add("payments.csv: το αρχείο δεν βρέθηκε");
            }
        } else {
            errors.add("payments.csv: το αρχείο δεν βρέθηκε");
        }

        if (!errors.isEmpty()) {
            for (String err : errors) {
                System.err.println(err);
            }
            System.exit(1);
        }

        switch (command) {
            case "check" -> System.out.println("ΟΚ");
            case "split" -> {
                if (args.length < 3) {
                    System.err.println("Λείπει ο μήνας (YYYY-MM)");
                    System.exit(1);
                }
                YearMonth month = YearMonth.parse(args[2]);
                List<Expense> monthExpenses = filterExpensesByMonth(allExpenses, month);
                ExpenseSplitter.printSplitTable(flats, monthExpenses);
            }
            case "statement" -> {
                if (args.length < 4) {
                    System.err.println("Χρήση: statement <YYYY-MM> <flatId>");
                    System.exit(1);
                }
                YearMonth month = YearMonth.parse(args[2]);
                String flatId = args[3];
                Flat targetFlat = findFlat(flats, flatId);
                if (targetFlat == null) {
                    System.err.println("Άγνωστο διαμέρισμα: " + flatId);
                    System.exit(1);
                }
                printStatement(targetFlat, flats, allExpenses, payments, month, billingService);
            }
            case "debts" -> {
                if (args.length < 3) {
                    System.err.println("Λείπει ο μήνας (YYYY-MM)");
                    System.exit(1);
                }
                YearMonth month = YearMonth.parse(args[2]);
                printDebts(flats, allExpenses, payments, month, billingService);
            }
            default -> {
                System.err.println("Άγνωστη λειτουργία: " + command);
                System.exit(1);
            }
        }
    }

    private static File findPaymentsFile(File dataDir) {
        File lower = new File(dataDir, "payments.csv");
        if (lower.exists()) {
            return lower;
        }
        File upper = new File(dataDir, "payments.CSV");
        return upper.exists() ? upper : lower;
    }

    private static Flat findFlat(List<Flat> flats, String flatId) {
        for (Flat f : flats) {
            if (f.getId().equals(flatId)) {
                return f;
            }
        }
        return null;
    }

    private static List<Expense> filterExpensesByMonth(List<Expense> expenses, YearMonth month) {
        List<Expense> result = new ArrayList<>();
        for (Expense e : expenses) {
            if (YearMonth.from(e.getDate()).equals(month)) {
                result.add(e);
            }
        }
        return result;
    }

    private static void printStatement(
            Flat targetFlat,
            List<Flat> flats,
            List<Expense> allExpenses,
            List<Payment> payments,
            YearMonth month,
            BillingService billingService
    ) {
        int flatIndex = flats.indexOf(targetFlat);
        YearMonth prevMonth = month.minusMonths(1);

        Map<String, FlatBalance> prevBalances = billingService.calculateBalances(flats, allExpenses, payments, prevMonth);
        long previousBalance = prevBalances.get(targetFlat.getId()).finalBalance();

        List<Expense> monthExpenses = filterExpensesByMonth(allExpenses, month);
        long tenantTotal = 0;
        long ownerTotal = 0;

        List<String> tenantLines = new ArrayList<>();
        List<String> ownerLines = new ArrayList<>();

        for (Expense exp : monthExpenses) {
            long[] shares = ExpenseSplitter.allocateExpense(exp, flats);
            long share = shares[flatIndex];
            if (share == 0) {
                continue;
            }

            String row = String.format("%s %s | %s | %s",
                    exp.getDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    exp.getDescription(),
                    MoneyUtils.formatCents(exp.getPaymentAmountInCents()),
                    MoneyUtils.formatCents(share));

            if (exp.getPayer() == Payer.TENANT && targetFlat.getTenant() != null) {
                tenantLines.add(row);
                tenantTotal += share;
            } else {
                ownerLines.add(row);
                ownerTotal += share;
            }
        }

        long monthPayments = billingService.getMonthPayments(payments, targetFlat.getId(), month);
        long newBalance = previousBalance + tenantTotal + ownerTotal - monthPayments;

        System.out.println("Διαμέρισμα: " + targetFlat.getId());
        System.out.println("Μήνας: " + month);
        System.out.println("Ιδιοκτήτης: " + targetFlat.getOwner());
        System.out.println("Ένοικος: " + (targetFlat.getTenant() == null ? "-" : targetFlat.getTenant()));
        System.out.println("Χρεώσεις ενοίκου");
        for (String line : tenantLines) {
            System.out.println(line);
        }
        System.out.println("Σύνολο | " + MoneyUtils.formatCents(tenantTotal));
        System.out.println("Χρεώσεις ιδιοκτήτη");
        for (String line : ownerLines) {
            System.out.println(line);
        }
        System.out.println("Σύνολο | " + MoneyUtils.formatCents(ownerTotal));
        System.out.println("Προηγούμενο υπόλοιπο | " + MoneyUtils.formatCents(previousBalance));
        System.out.println("Πληρωμές μήνα | " + MoneyUtils.formatCents(monthPayments));
        System.out.println("Νέο υπόλοιπο | " + MoneyUtils.formatCents(newBalance));
    }

    private static void printDebts(
            List<Flat> flats,
            List<Expense> allExpenses,
            List<Payment> payments,
            YearMonth month,
            BillingService billingService
    ) {
        Map<String, FlatBalance> balances = billingService.calculateBalances(flats, allExpenses, payments, month);
        Map<String, Integer> flatOrder = new LinkedHashMap<>();
        for (int i = 0; i < flats.size(); i++) {
            flatOrder.put(flats.get(i).getId(), i);
        }

        List<FlatBalance> debtors = new ArrayList<>();
        for (FlatBalance fb : balances.values()) {
            if (fb.finalBalance() > 0) {
                debtors.add(fb);
            }
        }

        debtors.sort(Comparator
                .comparingLong(FlatBalance::finalBalance).reversed()
                .thenComparingInt(fb -> flatOrder.get(fb.getFlatId())));

        for (FlatBalance fb : debtors) {
            System.out.println(fb.getFlatId() + " | " + MoneyUtils.formatCents(fb.finalBalance()));
        }
    }
}