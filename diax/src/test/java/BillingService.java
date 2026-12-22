
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class BillingService {
    //Ελεγχος βαρους//
    public boolean validateMillesimals(List<Flat> flats, List<String> errors){
        int totalElevatorWeight=0;
        int totalGeneralWeight=0;
        int totalHeatingWeight=0;

        for(Flat flat : flats){
            totalElevatorWeight+=flat.getElevatorShare();
            totalGeneralWeight+=flat.getGeneralShare();
            totalHeatingWeight+=flat.getHeatingShare();
        }
        if(totalElevatorWeight!=1000 || totalGeneralWeight!=1000 || totalHeatingWeight!=1000){
            errors.add("Invalid weights");
            return false;
        }else {
            return true;
        }
    }

    public Map<String, FlatBalance> calculateBalances(
            List<Flat> flats,
            List<Expense> expenses,
            List<Payment> payments,
            YearMonth targetMonth
    ){

        LinkedHashMap<String, FlatBalance> balances=new LinkedHashMap<>();

        for(Flat flat : flats){
            balances.put(flat.getId(), new FlatBalance(flat.getId()));
        }
        LocalDate endOfMonth = targetMonth.atEndOfMonth();

        for(Expense expense : expenses){
            //Φιλτραρισμα για χρεωση εως τελη του μηνος//
            if(!expense.getDate().isAfter(endOfMonth)){
            long[] shares= ExpenseSplitter.allocateExpense(expense, flats);

            for(int i=0; i<flats.size(); i++){
                long shareCents = shares[i];
                if(shareCents==0){
                    continue;
                }

                Flat flat = flats.get(i);
                FlatBalance balance= balances.get(flat.getId());

                if(expense.getPayer() == Payer.TENANT && flat.getTenant()!=null){
                    //Ελεγχος εαν υπάρχει νοικαρέος//
                    balance.addTenantCharges(shareCents);
                }else{
                    balance.addOwnerCharges(shareCents);
                }
            }
        }
}

        for(Payment payment : payments){
            if(!payment.getDate().isAfter(endOfMonth)){
                FlatBalance balance = balances.get(payment.getId());
                if(balance != null){
                    balance.addPaymentChanges(payment.getPaymentAmountInCents());
                }
            }
        }
        return balances;

    }
}
