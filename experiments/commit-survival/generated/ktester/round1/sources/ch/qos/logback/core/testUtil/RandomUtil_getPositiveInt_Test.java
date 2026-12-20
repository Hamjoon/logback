package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Random;
import java.util.stream.Stream;

class RandomUtil_getPositiveInt_Test {

    /**
     * Original Random instance – restored after each test to avoid side‑effects.
     */
    private Random originalRandom;

    /**
     * Simple {@link Random} subclass that returns a predefined sequence of ints.
     */
    private static class FixedRandom extends Random {

        private final int[] values;

        private int index = 0;

        FixedRandom(int... values) {
            this.values = values.clone();
        }

        @Override
        public int nextInt() {
            int val = values[index];
            index = (index + 1) % values.length;
            return val;
        }
    }

    /**
     * Data holder for single‑value test cases.
     */
    private static class SingleValueCase {

        final int stubValue;

        final int expected;

        final String description;

        SingleValueCase(int stubValue, int expected, String description) {
            this.stubValue = stubValue;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach()throws Exception {
        // Capture the current Random so we can restore it later.
        originalRandom = getStaticRandom();
    }

    @AfterEach
    void teardownAfterEach()throws Exception {
        // Restore the original Random to keep test isolation.
        setStaticRandom(originalRandom);
    }

    /**
     * Retrieves the private static {@code random} field from {@link RandomUtil}.
     */
    private static Random getStaticRandom() throws Exception {
        Field field = RandomUtil.class.getDeclaredField("random");
        field.setAccessible(true);
        return (Random) field.get(null);
    }

    /**
     * Replaces the private static {@code random} field in {@link RandomUtil}.
     */
    private static void setStaticRandom(Random newRandom) throws Exception {
        Field field = RandomUtil.class.getDeclaredField("random");
        field.setAccessible(true);
        field.set(null, newRandom);
    }

    /**
     * Supplies the single‑value test cases (negative, zero, positive, etc.).
     */
    private static Stream<SingleValueCase> singleValueCases() {
        return Stream.of(new SingleValueCase(-5, 5, "Inject a deterministic Random that returns -5. The method should convert the negative value to its absolute value, returning 5."), new SingleValueCase(0, 0, "Inject a deterministic Random that returns 0. The branch `r < 0` is not taken, so the method should return 0 unchanged."), new SingleValueCase(7, 7, "Inject a deterministic Random that returns 7. Since the value is already positive, the method should return 7 directly."), new SingleValueCase(Integer.MIN_VALUE, Integer.MIN_VALUE, "Inject a deterministic Random that returns Integer.MIN_VALUE (-2147483648). The `r < 0` branch is taken, but negating Integer.MIN_VALUE overflows and yields the same value. The method should return -2147483648."), new SingleValueCase(-1, 1, "Inject a deterministic Random that returns -1. The method should flip the sign and return 1."), new SingleValueCase(Integer.MAX_VALUE, Integer.MAX_VALUE, "Inject a deterministic Random that returns Integer.MAX_VALUE (2147483647). The value is already positive, so the method should return it unchanged."), new SingleValueCase(-2147483647, 2147483647, "Inject a deterministic Random that returns -2147483647 (Integer.MIN_VALUE + 1). After negation the result should be 2147483647, the maximum positive int."));
    }

    /**
     * The method must never return a negative value.
     */
    @Test
    void shouldReturnNonNegativeValue() {
        int result = RandomUtil.getPositiveInt();
        assertTrue(result >= 0, "Result should be non‑negative, but was " + result);
    }

    /**
     * Over many invocations the method should be able to produce both zero
     * and a non‑zero value, showing that the absolute‑value conversion works.
     */
    @Test
    void shouldBeAbleToReturnZeroAndNonZeroValues() {
        boolean seenZero = false;
        boolean seenNonZero = false;
        // Try a reasonable number of attempts; the chance of never seeing a zero
        // with a uniform Random int is 1/2^31, so a few dozen attempts are enough.
        for (int i = 0; i < 100; i++) {
            int value = RandomUtil.getPositiveInt();
            if (value == 0) {
                seenZero = true;
            } else {
                seenNonZero = true;
            }
            if (seenZero && seenNonZero) {
                break;
            }
        }
        assertTrue(seenZero, "Expected to see a zero value after several invocations");
        assertTrue(seenNonZero, "Expected to see a non‑zero value after several invocations");
    }

    /**
     * Repeated calls should produce a distribution of values; this test
     * simply ensures that we get a variety of results, which indirectly
     * confirms that negative numbers are being turned positive.
     */
    @Test
    void shouldProduceVariedResults() {
        int first = RandomUtil.getPositiveInt();
        int second = RandomUtil.getPositiveInt();
        // It's possible (though unlikely) that two consecutive calls return the same value.
        // We therefore repeat until we either see a difference or reach a safety limit.
        int attempts = 0;
        while (first == second && attempts < 10) {
            second = RandomUtil.getPositiveInt();
            attempts++;
        }
        // At least one pair of distinct values is expected in normal operation.
        assertNotEquals(first, second, "Two consecutive calls returned the same value; " + "this is highly unlikely for a properly random implementation");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("singleValueCases")
    void shouldConvertAccordingToProvidedStub(SingleValueCase tc) throws Exception {
        // Arrange: inject a FixedRandom that always returns the stub value.
        setStaticRandom(new FixedRandom(tc.stubValue));
        // Act
        int actual = RandomUtil.getPositiveInt();
        // Assert
        assertEquals(tc.expected, actual, "Failed case: " + tc.description);
    }

    /**
     * Multiple sequential calls with a predefined sequence.
     *
     * The sequence contains both negative and non‑negative numbers.
     * The test verifies that each returned value is non‑negative **or**
     * equals {@code Integer.MIN_VALUE} (the only value that stays negative
     * after the absolute‑value conversion due to overflow).
     */
    @Test
    void shouldHandleMultipleSequentialCallsNonNegative() throws Exception {
        int[] sequence = new int[] { -5, 0, 7, Integer.MIN_VALUE, -1, 123456 };
        setStaticRandom(new FixedRandom(sequence));
        for (int i = 0; i < sequence.length; i++) {
            int result = RandomUtil.getPositiveInt();
            int expected = sequence[i];
            // Apply the same conversion logic that the method uses for comparison.
            int transformed = expected < 0 ? -expected : expected;
            // Integer.MIN_VALUE is a special case where -expected == expected.
            if (expected == Integer.MIN_VALUE) {
                assertEquals(Integer.MIN_VALUE, result, "Result for Integer.MIN_VALUE should remain unchanged");
            } else {
                assertEquals(transformed, result, "Unexpected conversion for input " + expected);
                assertTrue(result >= 0, "Result should be non‑negative, but was " + result);
            }
        }
    }

    /**
     * Sanity check without any injection: invoke the method many times
     * and ensure that no negative values are ever produced.
     */
    @Test
    void shouldNeverReturnNegativeInRandomDistribution() {
        for (int i = 0; i < 10_000; i++) {
            int value = RandomUtil.getPositiveInt();
            assertTrue(value >= 0, "Encountered a negative value (" + value + ") in iteration " + i);
        }
    }
}