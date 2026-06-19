package gl.dkondrat;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.LongStream;

/**
 * A hash router that maps identifiers to groups based on predefined proportions.
 */
public class HashRouter {
    private final Map<String, Double> GROUPS;

    public HashRouter() {
        GROUPS = new LinkedHashMap<>();

        GROUPS.put("A", 0.1); // 10%
        GROUPS.put("B", 0.3); // 30%
        GROUPS.put("C", 0.25); // 25%
        GROUPS.put("D", 0.35); // 35%
    }

    public String toGroup(long hashedIdentifier) {
        // map hash to a number from 0 to 99
        long bucket = Math.abs(hashedIdentifier % 100);

        // offset to include already processed groups
        double accumulatedProportion = 0.0;

        for (Map.Entry<String, Double> entry : GROUPS.entrySet()) {
            accumulatedProportion += entry.getValue();

            // convert the accumulated proportion to an integer boundary (e.g., 0.4 t0 40)
            // rounding with Math.round ensures 100% accuracy without double precision issues
            long currentBoundary = Math.round(accumulatedProportion * 100);

            // check if bucker fails under the current group
            if (bucket < currentBoundary) {
                return entry.getKey();
            }
        }

        return null;
    }

    public static void main(String[] args) {
        var router = new HashRouter();

        // demo on random hashes
        LongStream.generate(() -> ThreadLocalRandom.current().nextLong())
                .limit( 1000L )
                .forEach(hash -> {
                    String group = router.toGroup(hash);
                    System.out.println("Hash: " + hash + " -> Group: " + group);
                });
    }
}
