public interface AllocationStrategy {
    int getWeight(Flat flat);
    int getColumnIndex();
}

