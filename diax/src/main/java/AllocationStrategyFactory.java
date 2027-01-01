import java.util.HashMap;
import java.util.Map;

// Factory
public class AllocationStrategyFactory {
    private static final Map<String, AllocationStrategy> FIXED_STRATEGIES = new HashMap<>();

    static {
        FIXED_STRATEGIES.put("ΓΕΝΙΚΑ", new GeneralStrategy());
        FIXED_STRATEGIES.put("ΑΝΕΛΚΥΣΤΗΡΑΣ", new ElevatorStrategy());
        FIXED_STRATEGIES.put("ΘΕΡΜΑΝΣΗ", new HeatingStrategy());
        FIXED_STRATEGIES.put("ΙΣΟΠΟΣΑ", new EqualShareStrategy());
    }

    public static AllocationStrategy fromString(String rawKey) {
        if (FIXED_STRATEGIES.containsKey(rawKey)) {
            return FIXED_STRATEGIES.get(rawKey);
        }
        if (rawKey.startsWith("ΔΙΑΜΕΡΙΣΜΑ:")) {
            String code = rawKey.substring("ΔΙΑΜΕΡΙΣΜΑ:".length()).trim();
            if (code.isEmpty()) {
                throw new IllegalArgumentException("Λείπει ο κωδικός διαμερίσματος");
            }
            return new FlatStrategy(code);
        }
        throw new IllegalArgumentException("Άγνωστο κλειδί κατανομής: " + rawKey);
    }
}
