public class FlatStrategy implements AllocationStrategy {
    private final String targetFlatCode;

    public FlatStrategy(String targetFlatCode) {
        this.targetFlatCode = targetFlatCode;
    }

    @Override
    public int getWeight(Flat flat) {
        return flat.getId().equals(targetFlatCode) ? 1 : 0;
    }

    @Override
    public int getColumnIndex() { return 4; }
}