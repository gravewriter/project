import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class CsvReader {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static List<Flat> readFlats(File file, String relativeName, List<String> errors) throws FileNotFoundException {
        List<Flat> flats = new ArrayList<>();
        int lineNum = 0;

        try (Scanner scanner = new Scanner(file, "UTF-8")) {
            while (scanner.hasNextLine()) {
                lineNum++;
                String line = scanner.nextLine().trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(";", -1);
                if (parts.length != 7) {
                    errors.add(relativeName + ":" + lineNum + ": αναμένονται 7 πεδία");
                    continue;
                }

                try {
                    String code = parts[0].trim();
                    int floor = Integer.parseInt(parts[1].trim());
                    String owner = parts[2].trim();
                    String tenant = parts[3].trim();
                    int general = Integer.parseInt(parts[4].trim());
                    int elevator = Integer.parseInt(parts[5].trim());
                    int heating = Integer.parseInt(parts[6].trim());

                    flats.add(new Flat(code, floor, owner, tenant, general, elevator, heating));
                } catch (Exception e) {
                    errors.add(relativeName + ":" + lineNum + ": σφάλμα μορφής δεδομένων");
                }
            }
        }
        return flats;
    }

    public static List<Expense> readExpenses(File file, String relativeName, Set<String> validFlatIds, List<String> errors)
            throws FileNotFoundException {
        List<Expense> expenses = new ArrayList<>();
        int lineNum = 0;

        try (Scanner scanner = new Scanner(file, "UTF-8")) {
            while (scanner.hasNextLine()) {
                lineNum++;
                String line = scanner.nextLine().trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(";", -1);
                if (parts.length != 5) {
                    errors.add(relativeName + ":" + lineNum + ": αναμένονται 5 πεδία");
                    continue;
                }

                try {
                    LocalDate date = LocalDate.parse(parts[0].trim(), DATE_FMT);
                    String description = parts[1].trim();
                    long amountCents = MoneyUtils.parseToCents(parts[2].trim());

                    String rawKey = parts[3].trim();
                    AllocationStrategy strategy = AllocationStrategyFactory.fromString(rawKey);
                    if (strategy instanceof FlatStrategy) {
                        String targetId = rawKey.substring("ΔΙΑΜΕΡΙΣΜΑ:".length()).trim();
                        if (!validFlatIds.contains(targetId)) {
                            errors.add(relativeName + ":" + lineNum + ": άγνωστο διαμέρισμα " + targetId);
                            continue;
                        }
                    }

                    String rawPayer = parts[4].trim();
                    Payer payer;
                    if (rawPayer.equals("ΕΝΟΙΚΟΣ")) {
                        payer = Payer.TENANT;
                    } else if (rawPayer.equals("ΙΔΙΟΚΤΗΤΗΣ")) {
                        payer = Payer.OWNER;
                    } else {
                        errors.add(relativeName + ":" + lineNum + ": άγνωστος υπόχρεος " + rawPayer);
                        continue;
                    }

                    expenses.add(new Expense(date, description, amountCents, payer, strategy));
                } catch (IllegalArgumentException e) {
                    errors.add(relativeName + ":" + lineNum + ": " + e.getMessage());
                } catch (Exception e) {
                    errors.add(relativeName + ":" + lineNum + ": σφάλμα μορφής δεδομένων");
                }
            }
        }
        return expenses;
    }

    public static List<Expense> readAllExpenses(File expensesDir, String relativeName, Set<String> validFlatIds, List<String> errors) {
        List<Expense> allExpenses = new ArrayList<>();
        File[] files = expensesDir.listFiles();
        if (files == null) {
            errors.add(relativeName + ": αδυναμία ανάγνωσης φακέλου εξόδων");
            return allExpenses;
        }
        Arrays.sort(files, Comparator.comparing(File::getName));
        for (File file : files) {
            if (file.isFile() && file.getName().toLowerCase().endsWith(".csv")) {
                String relPath = relativeName + "/" + file.getName();
                try {
                    allExpenses.addAll(readExpenses(file, relPath, validFlatIds, errors));
                } catch (FileNotFoundException e) {
                    errors.add(relPath + ": το αρχείο δεν βρέθηκε");
                }
            }
        }
        return allExpenses;
    }

    public static List<Payment> readPayments(File file, String relativeName, Set<String> validFlatIds, List<String> errors)
            throws FileNotFoundException {
        List<Payment> payments = new ArrayList<>();
        int lineNum = 0;

        try (Scanner scanner = new Scanner(file, "UTF-8")) {
            while (scanner.hasNextLine()) {
                lineNum++;
                String line = scanner.nextLine().trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(";", -1);
                if (parts.length != 3) {
                    errors.add(relativeName + ":" + lineNum + ": αναμένονται 3 πεδία");
                    continue;
                }

                try {
                    LocalDate date = LocalDate.parse(parts[0].trim(), DATE_FMT);
                    String flatId = parts[1].trim();
                    if (!validFlatIds.contains(flatId)) {
                        errors.add(relativeName + ":" + lineNum + ": άγνωστο διαμέρισμα " + flatId);
                        continue;
                    }

                    long amountCents = MoneyUtils.parseToCents(parts[2].trim());
                    if (amountCents <= 0) {
                        errors.add(relativeName + ":" + lineNum + ": το ποσό πληρωμής πρέπει να είναι θετικό");
                        continue;
                    }

                    payments.add(new Payment(date, flatId, amountCents));
                } catch (IllegalArgumentException e) {
                    errors.add(relativeName + ":" + lineNum + ": " + e.getMessage());
                } catch (Exception e) {
                    errors.add(relativeName + ":" + lineNum + ": σφάλμα μορφής δεδομένων");
                }
            }
        }
        return payments;
    }
}