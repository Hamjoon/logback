package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Random;
import java.util.stream.Stream;

class RandomUtil_getPositiveInt_Test {

    /**
     * Supplies the test data for {@link #getPositiveInt_behaviour(int, int, String)}.
     *
     * @return a stream of arguments: mocked Random.nextInt() value, expected result, description
     */
    private static Stream<Arguments> provideRandomValues() {
        return Stream.of(// Mock Random.nextInt() to return a negative value (-5). The method should convert it to its absolute value, returning 5.
        Arguments.of(-5, 5, "Negative input should be converted to positive"), // Mock Random.nextInt() to return zero. Zero is not less than zero, so the method should return 0 unchanged.
        Arguments.of(0, 0, "Zero input should be returned unchanged"), // Mock Random.nextInt() to return a positive value (42). The method should leave the value unchanged and return 42.
        Arguments.of(42, 42, "Positive input should be returned unchanged"), // Mock Random.nextInt() to return Integer.MIN_VALUE (-2147483648). Negating this value overflows and yields the same negative value,
        // so the method returns Integer.MIN_VALUE.
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "Integer.MIN_VALUE should remain unchanged due to overflow"));
    }

    /**
     * Utility method to read a static field via reflection.
     *
     * @param clazz the class containing the field
     * @param fieldName the name of the static field
     * @return the current value of the field
     * @throws Exception if reflection fails
     */
    private static Object getStaticField(Class<?> clazz, String fieldName) throws Exception {
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(null);
    }

    /**
     * Utility method to set a static field via reflection.
     *
     * @param clazz the class containing the field
     * @param fieldName the name of the static field
     * @param value the new value to assign
     * @throws Exception if reflection fails
     */
    private static void setStaticField(Class<?> clazz, String fieldName, Object value) throws Exception {
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, value);
    }

    @Test
    @DisplayName("RandomUtil.getPositiveInt() should always return a non‑negative integer")
    void getPositiveInt_returnsNonNegative() {
        // invoke the method several times to increase confidence
        for (int i = 0; i < 1_000; i++) {
            int result = RandomUtil.getPositiveInt();
            assertTrue(result >= 0, () -> "Expected a non‑negative integer, but got " + result);
        }
    }

    /**
     * Parameterised test that verifies the conversion logic for specific
     * values returned by {@code Random.nextInt()}.
     *
     * <ul>
     *   <li>Negative values are turned into their absolute value.</li>
     *   <li>Zero is returned unchanged.</li>
     *   <li>Positive values are returned unchanged.</li>
     *   <li>Integer.MIN_VALUE cannot be negated (overflow) and is returned as‑is.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideRandomValues")
    void getPositiveInt_behaviour(int mockedReturn, int expected, String description) throws Exception {
        // Preserve the original Random instance
        Random originalRandom = (Random) getStaticField(RandomUtil.class, "random");
        // Create and configure a mock Random
        Random mockRandom = Mockito.mock(Random.class);
        Mockito.when(mockRandom.nextInt()).thenReturn(mockedReturn);
        // Inject the mock into RandomUtil
        setStaticField(RandomUtil.class, "random", mockRandom);
        try {
            int actual = RandomUtil.getPositiveInt();
            assertEquals(expected, actual, () -> "Failed case: " + description + ". Expected " + expected + " but got " + actual);
        } finally {
            // Restore the original Random to avoid side‑effects on other tests
            setStaticField(RandomUtil.class, "random", originalRandom);
        }
    }
}
