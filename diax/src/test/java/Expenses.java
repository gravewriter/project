import java.time.LocalDate;

public class Expenses {
    private LocalDate date;
    private String description;
    private double paymentAmount;
    private ShareCategory category;
    private Payer payer;

    public Expenses(LocalDate date, String description, double paymentAmount, ShareCategory category, Payer payer) {
        this.date = date;
        this.description = description;
        this.paymentAmount = paymentAmount;
        this.category = category;
        this.payer = payer;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public double getPaymentAmount() {
        return paymentAmount;
    }

    public ShareCategory getCategory() {
        return category;
    }

    public Payer getPayer() {
        return payer;
    }
}
