package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Duration_getMilliseconds_Test {

    // Reusable Duration instances for the tests
    private Duration durationFromConstructor;

    private Duration durationFromValueOf;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a Duration with a known millisecond value for constructor tests
        durationFromConstructor = new Duration(12345L);
        // Initialise a Duration via the public factory method for parsing tests
        durationFromValueOf = Duration.valueOf("2 seconds");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required but keeps the pattern consistent)
        durationFromConstructor = null;
        durationFromValueOf = null;
    }

    private static Stream<Arguments> factoryMethodPositiveProvider() {
        return Stream.of(// buildByMilliseconds
        arguments("buildByMilliseconds", 0.0, 0L), arguments("buildByMilliseconds", 1234.56, 1234L), // buildBySeconds
        arguments("buildBySeconds", 2.5, 2500L), // buildByMinutes
        arguments("buildByMinutes", 1.5, 90_000L), // buildByHours
        arguments("buildByHours", 0.1, 360_000L), // buildByDays
        arguments("buildByDays", 0.5, 43_200_000L));
    }

    private static Stream<Arguments> factoryMethodNegativeProvider() {
        return Stream.of(arguments("buildByMilliseconds", -10.7, -10L), arguments("buildBySeconds", -2.3, -2300L), arguments("buildByMinutes", -1.75, -105_000L), arguments("buildByHours", -0.25, -900_000L), arguments("buildByDays", -0.75, -64_800_000L));
    }

    private static Stream<Arguments> factoryMethodEdgeProvider() {
        return Stream.of(// Zero seconds
        arguments("buildBySeconds", 0.0, 0L), // Fractional seconds that truncate
        arguments("buildBySeconds", 1.999, 1999L), // Very small milliseconds that truncate to zero
        arguments("buildByMilliseconds", 0.0009, 0L), // Overflow – days
        arguments("buildByDays", 1_000_000_000_000.0, Long.MAX_VALUE), // Overflow – raw milliseconds (simulating Double.MAX_VALUE)
        arguments("buildByMilliseconds", 9_220_000_000_000_000.0, Long.MAX_VALUE));
    }

    private static Stream<Arguments> valueOfValidProvider() {
        return Stream.of(arguments("10ms", 10L), arguments("2.5s", 2_500L), arguments("1m", 60_000L), arguments("0.5h", 1_800_000L), arguments("1d", 86_400_000L), arguments("UNBOUNDED", Long.MAX_VALUE));
    }

    private static Stream<Arguments> valueOfInvalidProvider() {
        return Stream.of(arguments("abc", IllegalArgumentException.class), arguments("10", IllegalArgumentException.class), arguments("10xs", IllegalArgumentException.class), arguments("", IllegalArgumentException.class), arguments(null, NullPointerException.class));
    }

    /**
     * Calls the appropriate {@code Duration.buildBy...} method based on the supplied name.
     *
     * @param factoryMethod one of "buildByMilliseconds", "buildBySeconds",
     *                      "buildByMinutes", "buildByHours", "buildByDays"
     * @param value         the double value to pass to the factory
     * @return a {@link Duration} instance produced by the requested factory
     */
    private static Duration createDuration(String factoryMethod, double value) {
        switch(factoryMethod) {
            case "buildByMilliseconds":
                return Duration.buildByMilliseconds(value);
            case "buildBySeconds":
                return Duration.buildBySeconds(value);
            case "buildByMinutes":
                return Duration.buildByMinutes(value);
            case "buildByHours":
                return Duration.buildByHours(value);
            case "buildByDays":
                return Duration.buildByDays(value);
            default:
                throw new IllegalArgumentException("Unknown factory method: " + factoryMethod);
        }
    }

    @Test
    void getMilliseconds_returnsConstructorValue() {
        // given
        long expected = 12345L;
        // when
        long actual = durationFromConstructor.getMilliseconds();
        // then
        assertEquals(expected, actual, "Duration.getMilliseconds() should return the value supplied to the constructor");
    }

    @Test
    void getMilliseconds_returnsParsedValueFromValueOf_seconds() {
        // given
        // Duration.valueOf("2 seconds") was created in @BeforeEach
        // 2 seconds = 2000 milliseconds
        long expected = 2_000L;
        // when
        long actual = durationFromValueOf.getMilliseconds();
        // then
        assertEquals(expected, actual, "Duration.getMilliseconds() should return the correct milliseconds after parsing a seconds string");
    }

    @Test
    void getMilliseconds_returnsParsedValueFromValueOf_minutes() {
        // given
        // 1.5 * 60 * 1000 = 90_000 ms
        Duration d = Duration.valueOf("1.5 minutes");
        long expected = 90_000L;
        // when
        long actual = d.getMilliseconds();
        // then
        assertEquals(expected, actual, "Duration.getMilliseconds() should correctly handle fractional minute values");
    }

    @Test
    void getMilliseconds_returnsParsedValueFromValueOf_hours() {
        // given
        // 0.5 * 60 * 60 * 1000 = 1_800_000 ms
        Duration d = Duration.valueOf("0.5 hour");
        long expected = 1_800_000L;
        // when
        long actual = d.getMilliseconds();
        // then
        assertEquals(expected, actual, "Duration.getMilliseconds() should correctly handle fractional hour values");
    }

    @Test
    void getMilliseconds_returnsParsedValueFromValueOf_days() {
        // given
        // 24 * 60 * 60 * 1000 = 86_400_000 ms
        Duration d = Duration.valueOf("1 day");
        long expected = 86_400_000L;
        // when
        long actual = d.getMilliseconds();
        // then
        assertEquals(expected, actual, "Duration.getMilliseconds() should correctly handle day values");
    }

    @Test
    void getMilliseconds_handlesZeroAndNegativeValues() {
        // given
        Duration zero = new Duration(0L);
        Duration negative = new Duration(-500L);
        // when / then
        assertEquals(0L, zero.getMilliseconds(), "Zero milliseconds should be returned unchanged");
        assertEquals(-500L, negative.getMilliseconds(), "Negative milliseconds should be returned unchanged");
    }

    @ParameterizedTest(name = "[{index}] {0}({1}) → {2} ms")
    @MethodSource("factoryMethodPositiveProvider")
    void factoryMethods_positiveValues(String factoryMethod, double value, long expected) {
        Duration d = createDuration(factoryMethod, value);
        assertEquals(expected, d.getMilliseconds(), () -> String.format("%s(%s) should produce %d ms", factoryMethod, value, expected));
    }

    @ParameterizedTest(name = "[{index}] {0}({1}) → {2} ms")
    @MethodSource("factoryMethodNegativeProvider")
    void factoryMethods_negativeValues(String factoryMethod, double value, long expected) {
        Duration d = createDuration(factoryMethod, value);
        assertEquals(expected, d.getMilliseconds(), () -> String.format("%s(%s) should produce %d ms (truncated toward zero)", factoryMethod, value, expected));
    }

    @ParameterizedTest(name = "[{index}] {0}({1}) → {2} ms")
    @MethodSource("factoryMethodEdgeProvider")
    void factoryMethods_edgeCases(String factoryMethod, double value, long expected) {
        Duration d = createDuration(factoryMethod, value);
        assertEquals(expected, d.getMilliseconds(), () -> String.format("%s(%s) edge case expected %d ms", factoryMethod, value, expected));
    }

    @Test
    void buildUnbounded_returnsLongMaxValue() {
        Duration d = Duration.buildUnbounded();
        assertEquals(Long.MAX_VALUE, d.getMilliseconds(), "Duration.buildUnbounded() should have milliseconds equal to Long.MAX_VALUE");
    }

    @ParameterizedTest(name = "[{index}] valueOf(\"{0}\") → {1} ms")
    @MethodSource("valueOfValidProvider")
    void valueOf_validStrings(String input, long expected) {
        Duration d = Duration.valueOf(input);
        assertEquals(expected, d.getMilliseconds(), () -> String.format("valueOf(\"%s\") should produce %d ms", input, expected));
    }

    @ParameterizedTest(name = "[{index}] valueOf(\"{0}\") throws {1}")
    @MethodSource("valueOfInvalidProvider")
    void valueOf_invalidStrings(String input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Duration.valueOf(input), () -> String.format("valueOf(\"%s\") should throw %s", input, expectedException.getSimpleName()));
    }

    @Test
    void getMilliseconds_nullReference_throwsNullPointerException() {
        Duration d = null;
        assertThrows(NullPointerException.class, () -> d.getMilliseconds(), "Calling getMilliseconds() on a null reference should throw NullPointerException");
    }
}
