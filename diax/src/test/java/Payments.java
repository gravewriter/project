import java.time.LocalDate;

public class Payments {
    private LocalDate date;
    private String id;
    private double payAmount;

    public Payments(LocalDate date, String id, double payAmount) {
        this.date = date;
        this.id = id;
        this.payAmount = payAmount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getId() {
        return id;
    }

    public double getPayAmount() {
        return payAmount;
    }
}
