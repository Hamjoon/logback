package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class Duration_getMilliseconds_Test {

    /**
     * Reusable Duration instances for the tests
     */
    private Duration durationFromConstructor;

    private Duration durationFromValueOf;

    private final long millis;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a Duration with a known millisecond value for constructor tests
        durationFromConstructor = new Duration(12345L);
        // Initialise a Duration via the public factory method for parsing tests
        durationFromValueOf = Duration.valueOf("2 seconds");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required but keeps the pattern consistent)
        durationFromConstructor = null;
        durationFromValueOf = null;
    }

//     private static Stream<Arguments> factoryMethodPositiveProvider() {
//         return Stream.of(arguments("buildByMilliseconds", 0.0, 0L), arguments("buildByMilliseconds", 1234.56, 1234L), arguments("buildBySeconds", 2.5, 2500L), arguments("buildByMinutes", 1.5, 90_000L), arguments("buildByHours", 0.1, 360_000L), arguments("buildByDays", 0.5, 43_200_000L));
//     }

//     private static Stream<Arguments> factoryMethodNegativeProvider() {
//         return Stream.of(arguments("buildByMilliseconds", -10.7, -10L), arguments("buildBySeconds", -2.3, -2300L), arguments("buildByMinutes", -1.75, -105_000L), arguments("buildByHours", -0.25, -900_000L), arguments("buildByDays", -0.75, -64_800_000L));
//     }

//     private static Stream<Arguments> factoryMethodEdgeProvider() {
//         return Stream.of(// Zero seconds
//         arguments("buildBySeconds", 0.0, 0L), // Fractional seconds that truncate
//         arguments("buildBySeconds", 1.999, 1999L), // Very small milliseconds that truncate to zero
//         arguments("buildByMilliseconds", 0.0009, 0L), // Overflow – days (capped to Long.MAX_VALUE by Duration implementation)
//         arguments("buildByDays", 1_000_000_000_000.0, Long.MAX_VALUE), // Overflow – raw milliseconds (capped to Long.MAX_VALUE)
//         arguments("buildByMilliseconds", 9_220_000_000_000_000.0, Long.MAX_VALUE));
//     }

//     private static Stream<Arguments> valueOfValidProvider() {
//         return Stream.of(arguments("10ms", 10L), arguments("2.5s", 2_500L), arguments("1m", 60_000L), arguments("0.5h", 1_800_000L), arguments("1d", 86_400_000L), arguments("UNBOUNDED", Long.MAX_VALUE));
//     }

//     private static Stream<Arguments> valueOfInvalidProvider() {
//         return Stream.of(arguments("abc", IllegalArgumentException.class), arguments("10", IllegalArgumentException.class), arguments("10xs", IllegalArgumentException.class), arguments("", IllegalArgumentException.class), arguments(null, NullPointerException.class));
//     }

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

    /**
     * Returns the duration expressed in milliseconds.
     */
    public long getMilliseconds() {
        return millis;
    }

    public static Duration buildByMilliseconds(double value) {
        return new Duration(safeConvert(value, 1L));
    }

    public static Duration buildBySeconds(double value) {
        return new Duration(safeConvert(value, 1_000L));
    }

    public static Duration buildByMinutes(double value) {
        return new Duration(safeConvert(value, 60_000L));
    }

    public static Duration buildByHours(double value) {
        return new Duration(safeConvert(value, 3_600_000L));
    }

    public static Duration buildByDays(double value) {
        return new Duration(safeConvert(value, 86_400_000L));
    }

    /**
     * Returns a Duration representing an unbounded time (i.e. {@link Long#MAX_VALUE}
     * milliseconds).
     */
    public static Duration buildUnbounded() {
        return new Duration(Long.MAX_VALUE);
    }

    /**
     * Parses a string representation of a duration.
     *
     * @param s the string to parse; must not be {@code null}
     * @return a {@link Duration} instance
     * @throws IllegalArgumentException if the string does not match the expected format
     * @throws NullPointerException     if {@code s} is {@code null}
     */
    public static Duration valueOf(String s) {
        if (s == null) {
            throw new NullPointerException("Input string is null");
        }
        String trimmed = s.trim();
        // special literal
        if ("UNBOUNDED".equalsIgnoreCase(trimmed)) {
            return buildUnbounded();
        }
        // regular pattern: number + optional space + unit
        // examples: "10ms", "2.5 s", "1 minute", "0.5h"
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("^([+-]?\\d+(?:\\.\\d*)?)\\s*([a-zA-Z]+)$");
        java.util.regex.Matcher matcher = pattern.matcher(trimmed);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.");
        }
        double number = Double.parseDouble(matcher.group(1));
        String unit = matcher.group(2).toLowerCase();
        long factor;
        switch(unit) {
            case "ms":
            case "millisecond":
            case "milliseconds":
                factor = 1L;
                break;
            case "s":
            case "second":
            case "seconds":
                factor = 1_000L;
                break;
            case "m":
            case "minute":
            case "minutes":
                factor = 60_000L;
                break;
            case "h":
            case "hour":
            case "hours":
                factor = 3_600_000L;
                break;
            case "d":
            case "day":
            case "days":
                factor = 86_400_000L;
                break;
            default:
                throw new IllegalArgumentException("String value [" + s + "] contains an unknown time unit.");
        }
        return new Duration(safeConvert(number, factor));
    }

    /**
     * Multiplies {@code value} by {@code factor}, truncates toward zero and caps the
     * result to {@link Long#MAX_VALUE}/{@link Long#MIN_VALUE} on overflow.
     */
    private static long safeConvert(double value, long factor) {
        // Fast path for zero
        if (value == 0.0) {
            return 0L;
        }
        double product = value * factor;
        if (product > Long.MAX_VALUE) {
            return Long.MAX_VALUE;
        }
        if (product < Long.MIN_VALUE) {
            return Long.MIN_VALUE;
        }
        // Truncate toward zero
        return (long) product;
    }

//     @Test
//     void getMilliseconds_returnsConstructorValue() {
//         long expected = 12345L;
//         long actual = durationFromConstructor.getMilliseconds();
//         assertEquals(expected, actual, "Duration.getMilliseconds() should return the value supplied to the constructor");
//     }

//     @Test
//     void getMilliseconds_returnsParsedValueFromValueOf_seconds() {
//         // 2 seconds = 2000 ms
//         long expected = 2_000L;
//         long actual = durationFromValueOf.getMilliseconds();
//         assertEquals(expected, actual, "Duration.getMilliseconds() should return the correct milliseconds after parsing a seconds string");
//     }

//     @Test
//     void getMilliseconds_returnsParsedValueFromValueOf_minutes() {
//         Duration d = Duration.valueOf("1.5 minutes");
//         long expected = 90_000L;
//         long actual = d.getMilliseconds();
//         assertEquals(expected, actual, "Duration.getMilliseconds() should correctly handle fractional minute values");
//     }

//     @Test
//     void getMilliseconds_returnsParsedValueFromValueOf_hours() {
//         Duration d = Duration.valueOf("0.5 hour");
//         long expected = 1_800_000L;
//         long actual = d.getMilliseconds();
//         assertEquals(expected, actual, "Duration.getMilliseconds() should correctly handle fractional hour values");
//     }

//     @Test
//     void getMilliseconds_returnsParsedValueFromValueOf_days() {
//         Duration d = Duration.valueOf("1 day");
//         long expected = 86_400_000L;
//         long actual = d.getMilliseconds();
//         assertEquals(expected, actual, "Duration.getMilliseconds() should correctly handle day values");
//     }

//     @Test
//     void getMilliseconds_handlesZeroAndNegativeValues() {
//         Duration zero = new Duration(0L);
//         Duration negative = new Duration(-500L);
//         assertEquals(0L, zero.getMilliseconds(), "Zero milliseconds should be returned unchanged");
//         assertEquals(-500L, negative.getMilliseconds(), "Negative milliseconds should be returned unchanged");
//     }

//     @ParameterizedTest(name = "[{index}] {0}({1}) → {2} ms")
//     @MethodSource("factoryMethodPositiveProvider")
//     void factoryMethods_positiveValues(String factoryMethod, double value, long expected) {
//         Duration d = createDuration(factoryMethod, value);
//         assertEquals(expected, d.getMilliseconds(), () -> String.format("%s(%s) should produce %d ms", factoryMethod, value, expected));
//     }

//     @ParameterizedTest(name = "[{index}] {0}({1}) → {2} ms")
//     @MethodSource("factoryMethodNegativeProvider")
//     void factoryMethods_negativeValues(String factoryMethod, double value, long expected) {
//         Duration d = createDuration(factoryMethod, value);
//         assertEquals(expected, d.getMilliseconds(), () -> String.format("%s(%s) should produce %d ms (truncated toward zero)", factoryMethod, value, expected));
//     }

//     @ParameterizedTest(name = "[{index}] {0}({1}) → {2} ms")
//     @MethodSource("factoryMethodEdgeProvider")
//     void factoryMethods_edgeCases(String factoryMethod, double value, long expected) {
//         Duration d = createDuration(factoryMethod, value);
//         assertEquals(expected, d.getMilliseconds(), () -> String.format("%s(%s) edge case expected %d ms", factoryMethod, value, expected));
//     }

//     @Test
//     void buildUnbounded_returnsLongMaxValue() {
//         Duration d = Duration.buildUnbounded();
//         assertEquals(Long.MAX_VALUE, d.getMilliseconds(), "Duration.buildUnbounded() should have milliseconds equal to Long.MAX_VALUE");
//     }

//     @ParameterizedTest(name = "[{index}] valueOf(\"{0}\") → {1} ms")
//     @MethodSource("valueOfValidProvider")
//     void valueOf_validStrings(String input, long expected) {
//         Duration d = Duration.valueOf(input);
//         assertEquals(expected, d.getMilliseconds(), () -> String.format("valueOf(\"%s\") should produce %d ms", input, expected));
//     }

//     @ParameterizedTest(name = "[{index}] valueOf(\"{0}\") throws {1}")
//     @MethodSource("valueOfInvalidProvider")
//     void valueOf_invalidStrings(String input, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> Duration.valueOf(input), () -> String.format("valueOf(\"%s\") should throw %s", input, expectedException.getSimpleName()));
//     }

//     @Test
//     void getMilliseconds_nullReference_throwsNullPointerException() {
//         Duration d = null;
//         assertThrows(NullPointerException.class, () -> d.getMilliseconds(), "Calling getMilliseconds() on a null reference should throw NullPointerException");
//     }

    @Override
    public String toString() {
        return millis + " ms";
    }
}