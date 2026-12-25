import java.time.LocalDate;

public class Expense {
    private LocalDate date;
    private String description;
    private long paymentAmountInCents; // Ποσα σε λεπτα, ωστε να μην μπλεκουμε με το κομμα
    private Payer payer;
    private AllocationStrategy allocationStrategy; //στρατιγικη για να μοιραζεται διαφορετικα το βαρος σε καθε flat αναλογα την επιλογη ( ΔΙΑΜΕΡΙΣΜΑ, ΙΣΟΠΟΣΑ κλπ κλπ)



    public Expense(LocalDate date, String description, long paymentAmountInCents, Payer payer, AllocationStrategy allocationStrategy) {
        this.date = date;
        this.description = description;
        this.paymentAmountInCents = paymentAmountInCents;
        this.payer = payer;
        this.allocationStrategy = allocationStrategy;

    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public long getPaymentAmountInCents() {
        return paymentAmountInCents;
    }



    public Payer getPayer() {
        return payer;
    }

    public AllocationStrategy getAllocationStrategy() {
        return allocationStrategy;
    }
}
