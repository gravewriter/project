public class EqualShareStrategy implements AllocationStrategy {
    @Override
    public int getWeight(Flat flat) { return 1; }

    @Override
    public int getColumnIndex() { return 3; }
}
