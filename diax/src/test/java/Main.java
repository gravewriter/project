import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        List<String> errors = new ArrayList<>();

        File flatsFile = new File("dataTest/flats.csv");
        File expensesFile = new File("dataTest/expenses/2026-11.csv");
        File paymentsFile = new File("dataTest/payments.csv");

        List<Flat> flats = CsvReader.readFlats(flatsFile, errors);
        List<Expense> expenses = CsvReader.readExpenses(expensesFile, "expenses/2026-11.csv", errors);
        List<Payment> payments = CsvReader.readPayments(paymentsFile,"payments.csv", errors);

        if (!errors.isEmpty()) {
            for (String err : errors) {
                System.err.println(err);
            }
            return;
        }

        ExpenseSplitter.printSplitTable(flats, expenses);
    }
}
