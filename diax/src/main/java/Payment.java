import java.time.LocalDate;

public class Payment {
    private LocalDate date;
    private String id;
    private long paymentAmountInCents; // λεφτα σε λεπτα για να μην μπλεκουμε με κομματα

    public Payment(LocalDate date, String id, long paymentAmountInCents) {
        this.date = date;
        this.id = id;
        this.paymentAmountInCents = paymentAmountInCents;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getId() {
        return id;
    }

    public long getPaymentAmountInCents() {
        return paymentAmountInCents;
    }
}
