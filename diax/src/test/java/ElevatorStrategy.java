public class ElevatorStrategy implements AllocationStrategy {
    @Override
    public int getWeight(Flat flat) { return flat.getElevatorShare(); }

    @Override
    public int getColumnIndex() { return 1; }
}
