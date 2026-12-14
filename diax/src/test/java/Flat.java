public class Flat {
    private String id;
    private  int floor;
    private String owner;
    private String tenant;
    private long generalShare;
    private long elevatorShare;
    private long heatingShare;

    public Flat(String id, int floor, String owner, String tenant, long generalShare, long elevatorShare, long heatingShare) {
        this.id = id;
        this.floor = floor;
        this.owner = owner;
        this.tenant = tenant;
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

    public long getGeneralShare() {
        return generalShare;
    }

    public long getElevatorShare() {
        return elevatorShare;
    }

    public long getHeatingShare() {
        return heatingShare;
    }
}
