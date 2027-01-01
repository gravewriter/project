public class GeneralStrategy implements AllocationStrategy {
    @Override
    public int getWeight(Flat flat) { return flat.getGeneralShare(); }

    @Override
    public int getColumnIndex() { return 0; }
}
