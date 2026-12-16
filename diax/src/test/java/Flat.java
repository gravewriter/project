public class Flat {
    private String id;
    private  int floor;
    private String owner;
    private String tenant; // μπορει να ειναι null αν δεν υπαρχει tenant
    private int generalShare;
    private int elevatorShare;
    private int heatingShare;

    public Flat(String id, int floor, String owner, String tenant, int generalShare, int elevatorShare, int heatingShare) {
        this.id = id;
        this.floor = floor;
        this.owner = owner;
        this.tenant = (tenant == null || tenant.isBlank()) ? null : tenant; // περιπτωση που δεν υπαρχει tenant
        this.generalShare = generalShare;
        this.elevatorShare = elevatorShare;
        this.heatingShare = heatingShare;
    }

    public String getId() {
        return id;
    }

    public int getFloor() {
        return floor;
    }

    public String getOwner() {
        return owner;
    }

    public String getTenant() {
        return tenant;
    }

    public int getGeneralShare() {
        return generalShare;
    }

    public int getElevatorShare() {
        return elevatorShare;
    }

    public int getHeatingShare() {
        return heatingShare;
    }
}
