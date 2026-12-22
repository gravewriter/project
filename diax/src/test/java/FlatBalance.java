
public class FlatBalance {
    private final String flatId;
    private long tenantChargesCents;
    private long ownerChargesCents;
    private long paymentCents;

    public FlatBalance(String flatId){
        this.flatId=flatId;
    }

    public void addTenantCharges(long cents){
        this.tenantChargesCents+=cents;
    }

    public void addOwnerCharges(long cents){
        this.ownerChargesCents+=cents;
    }

    public void addPaymentChanges(long cents){
        this.paymentCents+=cents;
    }

    public long getTotalCharges(){
        return tenantChargesCents + ownerChargesCents;
    }

    public long finalBalance(){
        return getTotalCharges() - paymentCents;
    }

    public String getFlatId(){
        return flatId;
    }

    public long getOwnerChargesCents() {
        return ownerChargesCents;
    }

    public long getTenantChargesCents() {
        return tenantChargesCents;
    }

    public long getPaymentCents() {
        return paymentCents;
    }

}