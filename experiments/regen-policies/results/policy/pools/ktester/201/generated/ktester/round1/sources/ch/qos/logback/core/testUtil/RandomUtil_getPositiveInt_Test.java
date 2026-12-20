package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Random;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class RandomUtil_getPositiveInt_Test {

    /**
     * Holds the original {@code Random} instance so we can restore it after mocking.
     */
    private static Random originalRandom;

    @BeforeAll
    static void setupBeforeAll()throws Exception {
        // Capture the original Random instance once for later restoration.
        Field f = RandomUtil.class.getDeclaredField("random");
        f.setAccessible(true);
        originalRandom = (Random) f.get(null);
    }

    @BeforeEach
    void setupBeforeEach()throws Exception {
        // Ensure each test starts with the original Random (unless the test replaces it).
        restoreOriginalRandom();
    }

    @AfterEach
    void teardownAfterEach()throws Exception {
        // After each test, put back the original Random to keep tests independent.
        restoreOriginalRandom();
    }

    /**
     * Helper that puts the captured {@code originalRandom} back into the static field.
     */
    private void restoreOriginalRandom() throws Exception {
        Field f = RandomUtil.class.getDeclaredField("random");
        f.setAccessible(true);
        f.set(null, originalRandom);
    }

    /**
     * Parameter source for deterministic branch‑coverage tests.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>the value that the mocked {@code Random.nextInt()} should return</li>
     *   <li>the expected result of {@code getPositiveInt()}</li>
     *   <li>a description used as the test name</li>
     * </ul>
     */
    private static Stream<Arguments> mockedValuesProvider() {
        return Stream.of(// Positive value – the if‑branch is not taken.
        Arguments.of(42, 42, "positive value (42) – no branch taken"), // Zero – also skips the if‑branch.
        Arguments.of(0, 0, "zero – no branch taken"), // Negative non‑MIN value – should be negated.
        Arguments.of(-7, 7, "negative value (-7) – branch taken, negated"), // Integer.MIN_VALUE – overflow keeps the value unchanged.
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "Integer.MIN_VALUE – overflow, value unchanged"), // Integer.MAX_VALUE – positive, unchanged.
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "Integer.MAX_VALUE – positive, unchanged"), // -1 – becomes 1 after negation.
        Arguments.of(-1, 1, "negative one (-1) – becomes 1"), // -Integer.MAX_VALUE – becomes Integer.MAX_VALUE after negation.
        Arguments.of(-Integer.MAX_VALUE, Integer.MAX_VALUE, "negative Integer.MAX_VALUE (-2147483647) – becomes 2147483647"), // -123456789 – becomes 123456789 after negation.
        Arguments.of(-123456789, 123456789, "negative arbitrary value (-123456789) – becomes 123456789"));
    }

    /**
     * The contract of {@link RandomUtil#getPositiveInt()} is that it always
     * returns a non‑negative integer (zero or positive). Because the method
     * relies on a {@code java.util.Random} instance that cannot be injected,
     * we verify the contract by invoking the method repeatedly and asserting
     * that no negative value is ever produced.
     */
    @Test
    void getPositiveInt_ShouldNeverReturnNegative() {
        // Run the method many times to increase confidence that a negative
        // value is never returned (the implementation uses Math.abs on the
        // result of Random.nextInt()).
        final int iterations = 10_000;
        for (int i = 0; i < iterations; i++) {
            int value = RandomUtil.getPositiveInt();
            assertTrue(value >= 0, "RandomUtil.getPositiveInt() returned a negative value: " + value);
        }
    }

    /**
     * Verify that zero can be produced. While the probability is low,
     * we can force the situation by looping until we encounter zero
     * (with a reasonable upper bound to avoid an infinite loop in case
     * of an unexpected implementation change).
     */
    @Test
    void getPositiveInt_ShouldBeAbleToReturnZero() {
        final int maxAttempts = 1_000_000;
        boolean zeroSeen = false;
        for (int i = 0; i < maxAttempts && !zeroSeen; i++) {
            if (RandomUtil.getPositiveInt() == 0) {
                zeroSeen = true;
            }
        }
        assertTrue(zeroSeen, "Expected to see a zero value from RandomUtil.getPositiveInt() within " + maxAttempts + " attempts");
    }

    /**
     * Executes {@link RandomUtil#getPositiveInt()} with a mocked {@code Random}
     * that returns a predefined value. Verifies that the method returns the
     * expected result for each branch/edge case.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("mockedValuesProvider")
    void getPositiveInt_MockedRandom_ReturnsExpected(int mockedReturn, int expected, String description) throws Exception {
        // Arrange: create a mock Random that returns the desired int.
        Random mockRandom = mock(Random.class);
        when(mockRandom.nextInt()).thenReturn(mockedReturn);
        // Replace the private static field via reflection.
        Field f = RandomUtil.class.getDeclaredField("random");
        f.setAccessible(true);
        f.set(null, mockRandom);
        // Act
        int actual = RandomUtil.getPositiveInt();
        // Assert
        assertEquals(expected, actual, "When Random.nextInt() returns " + mockedReturn + ", expected " + expected + " but got " + actual);
    }

    /**
     * Contract test: with the real {@code Random} instance, invoke the method many
     * times and assert that the result is never negative. The only theoretically
     * possible negative result is {@code Integer.MIN_VALUE}, which is allowed
     * because negating it overflows back to the same value.
     */
    @Test
    void getPositiveInt_RealRandom_ThousandsOfCalls_NonNegativeOrMinValue() {
        final int iterations = 10_000;
        for (int i = 0; i < iterations; i++) {
            int value = RandomUtil.getPositiveInt();
            // Accept both non‑negative values and Integer.MIN_VALUE (the overflow case).
            boolean ok = value >= 0 || value == Integer.MIN_VALUE;
            assertTrue(ok, "Unexpected negative value: " + value);
        }
    }

    /**
     * Additional contract test with a larger sample size (100 000 calls) to
     * increase confidence that no negative values appear in normal operation.
     */
    @Test
    void getPositiveInt_RealRandom_HundredThousandCalls_NonNegativeOrMinValue() {
        final int iterations = 100_000;
        for (int i = 0; i < iterations; i++) {
            int value = RandomUtil.getPositiveInt();
            boolean ok = value >= 0 || value == Integer.MIN_VALUE;
            assertTrue(ok, "Unexpected negative value on iteration " + i + ": " + value);
        }
    }
}