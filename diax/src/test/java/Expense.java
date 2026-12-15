import java.time.LocalDate;

public class Expense {
    private LocalDate date;
    private String description;
    private long paymentAmountInCents;
    private Payer payer;
    private AllocationStrategy allocationStrategy;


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
