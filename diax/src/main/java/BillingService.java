import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BillingService {
    public boolean validateMillesimals(List<Flat> flats, List<String> errors) {
        int totalElevatorWeight = 0;
        int totalGeneralWeight = 0;
        int totalHeatingWeight = 0;

        for (Flat flat : flats) {
            totalElevatorWeight += flat.getElevatorShare();
            totalGeneralWeight += flat.getGeneralShare();
            totalHeatingWeight += flat.getHeatingShare();
        }

        boolean ok = true;
        if (totalGeneralWeight != 1000) {
            errors.add("flats.csv: τα χιλιοστά γενικών έχουν άθροισμα " + totalGeneralWeight);
            ok = false;
        }
        if (totalElevatorWeight != 1000) {
            errors.add("flats.csv: τα χιλιοστά ανελκυστήρα έχουν άθροισμα " + totalElevatorWeight);
            ok = false;
        }
        if (totalHeatingWeight != 1000) {
            errors.add("flats.csv: τα χιλιοστά θέρμανσης έχουν άθροισμα " + totalHeatingWeight);
            ok = false;
        }
        return ok;
    }

    public Map<String, FlatBalance> calculateBalances(
            List<Flat> flats,
            List<Expense> expenses,
            List<Payment> payments,
            YearMonth targetMonth
    ) {
        LinkedHashMap<String, FlatBalance> balances = new LinkedHashMap<>();
        for (Flat flat : flats) {
            balances.put(flat.getId(), new FlatBalance(flat.getId()));
        }

        LocalDate endOfMonth = targetMonth.atEndOfMonth();

        for (Expense expense : expenses) {
            if (!expense.getDate().isAfter(endOfMonth)) {
                long[] shares = ExpenseSplitter.allocateExpense(expense, flats);
                for (int i = 0; i < flats.size(); i++) {
                    long shareCents = shares[i];
                    if (shareCents == 0) {
                        continue;
                    }
                    Flat flat = flats.get(i);
                    FlatBalance balance = balances.get(flat.getId());
                    if (expense.getPayer() == Payer.TENANT && flat.getTenant() != null) {
                        balance.addTenantCharges(shareCents);
                    } else {
                        balance.addOwnerCharges(shareCents);
                    }
                }
            }
        }

        for (Payment payment : payments) {
            if (!payment.getDate().isAfter(endOfMonth)) {
                FlatBalance balance = balances.get(payment.getId());
                if (balance != null) {
                    balance.addPaymentChanges(payment.getPaymentAmountInCents());
                }
            }
        }

        return balances;
    }

    public long getMonthPayments(List<Payment> payments, String flatId, YearMonth targetMonth) {
        LocalDate start = targetMonth.atDay(1);
        LocalDate end = targetMonth.atEndOfMonth();
        long sum = 0;
        for (Payment p : payments) {
            if (p.getId().equals(flatId) && !p.getDate().isBefore(start) && !p.getDate().isAfter(end)) {
                sum += p.getPaymentAmountInCents();
            }
        }
        return sum;
    }
}