package gl.dkondrat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit test for HashRouter.
 */
@DisplayName("HashRouter Tests")
public class HashRouterTest {

    private HashRouter hashRouter;

    @BeforeEach
    public void setUp() {
        hashRouter = new HashRouter();
    }

    @Test
    @DisplayName("toGroup should handle negative hash values by taking absolute value")
    public void testNegativeHashValue() {
        String result1 = hashRouter.toGroup(-5);
        String result2 = hashRouter.toGroup(5);
        assertEquals(result1, result2);
    }

    @Test
    @DisplayName("toGroup should handle large hash values using modulo operation")
    public void testLargeHashValue() {
        String result1 = hashRouter.toGroup(105);
        String result2 = hashRouter.toGroup(5);
        assertEquals(result1, result2);
    }

    @Test
    @DisplayName("toGroup should handle absolute extreme values of 64-bit long range safely")
    void testToGroup_EdgeValues() {
        // Long.MAX_VALUE = 9223372036854775807 -> 9223372036854775807 % 100 = 7 -> Group A
        assertEquals("A", hashRouter.toGroup(Long.MAX_VALUE));

        // Long.MIN_VALUE = -9223372036854775808 -> -9223372036854775808 % 100 = -8 -> abs = 8 -> Group A
        // Note: Math.abs(Long.MIN_VALUE) overflows, but because you do modulo first (% 100 = -8), Math.abs(-8) safely becomes 8.
        assertEquals("A", hashRouter.toGroup(Long.MIN_VALUE));
    }

    @ParameterizedTest
    @DisplayName("toGroup map specific bucket values to their correct groups based on proportions")
    @CsvSource({
            "0, A",    // 0 % 100 = 0   -> Group A [0, 10)
            "9, A",    // 9 % 100 = 9   -> Group A
            "10, B",   // 10 % 100 = 10 -> Group B [10, 40)
            "39, B",   // 39 % 100 = 39 -> Group B
            "40, C",   // 40 % 100 = 40 -> Group C [40, 65)
            "64, C",   // 64 % 100 = 64 -> Group C
            "65, D",   // 65 % 100 = 65 -> Group D [65, 100)
            "99, D",   // 99 % 100 = 99 -> Group D
            "-1, A",   // abs(-1 % 100) = 1   -> Group A
            "-10, B",  // abs(-10 % 100) = 10 -> Group B
            "-40, C",  // abs(-40 % 100) = 40 -> Group C
            "-65, D"   // abs(-65 % 100) = 65 -> Group D
    })
    void testToGroupSpecificBuckets(long hashedIdentifier, String expectedGroup) {
        assertEquals(expectedGroup, hashRouter.toGroup(hashedIdentifier));
    }
}
