public class HeatingStrategy implements AllocationStrategy {
    @Override
    public int getWeight(Flat flat) { return flat.getHeatingShare(); }

    @Override
    public int getColumnIndex() { return 2; }
}