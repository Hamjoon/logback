package ch.qos.logback.core.util;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class Duration_valueOf_Test {

    /**
     * Coefficient for converting seconds to milliseconds.
     */
    public static final long SECONDS_COEFFICIENT = 1_000L;

    // 60 000 000
    public static final long MINUTES_COEFFICIENT = 60L * SECONDS_COEFFICIENT * 1_000L;

    // 3 600 000 000
    public static final long HOURS_COEFFICIENT = 60L * MINUTES_COEFFICIENT;

    // 86 400 000 000
    public static final long DAYS_COEFFICIENT = 24L * HOURS_COEFFICIENT;

    /**
     * Index of the numeric capturing group in the regex.
     */
    static final int DOUBLE_GROUP = 1;

    /**
     * Index of the unit capturing group in the regex.
     */
    static final int UNIT_GROUP = 2;

    /**
     * Pattern that matches a numeric value optionally followed by a unit.
     */
    static final Pattern DURATION_PATTERN = Pattern.compile("^\\s*([+-]?\\d+(?:\\.\\d+)?)(?:\\s*([a-zA-Z]+))?\\s*$");

    private final long milliseconds;

    /**
     * Provides all valid test cases for the parameterised test.
     */
//     static Stream<Arguments> validCases() {
//         return Stream.of(Arguments.of("100", "buildByMilliseconds", 100.0, "Empty unit defaults to milliseconds"), Arguments.of("250 milli", "buildByMilliseconds", 250.0, "'milli' unit"), Arguments.of("250 millisecond", "buildByMilliseconds", 250.0, "'millisecond' unit"), Arguments.of("5 second", "buildBySeconds", 5.0, "Standard second"), Arguments.of("5 seconde", "buildBySeconds", 5.0, "Alternative spelling 'seconde'"), Arguments.of("2 minute", "buildByMinutes", 2.0, "Minute unit"), Arguments.of("1 hour", "buildByHours", 1.0, "Hour unit"), Arguments.of("0.5 day", "buildByDays", 0.5, "Fractional day"), Arguments.of("10 SeCoNd", "buildBySeconds", 10.0, "Mixed‑case seconds"), Arguments.of("15 MINUTE", "buildByMinutes", 15.0, "Upper‑case minutes"), Arguments.of("1.75 hour", "buildByHours", 1.75, "Decimal hours"), Arguments.of("0.125 second", "buildBySeconds", 0.125, "Small fractional seconds"), Arguments.of("0", "buildByMilliseconds", 0.0, "Zero defaults to milliseconds"), Arguments.of("-3 second", "buildBySeconds", -3.0, "Negative seconds"));
//     }

    /**
     * Returns the duration expressed in milliseconds.
     */
    public long getMilliseconds() {
        return milliseconds;
    }

    /**
     * Builder used when the unit is omitted or the unit is a millisecond variant.
     */
    public static Duration buildByMilliseconds(double value) {
        // Truncate toward zero as required by the tests.
        return new Duration((long) value);
    }

    /**
     * Builder used for seconds.
     */
    public static Duration buildBySeconds(double value) {
        return new Duration((long) (value * SECONDS_COEFFICIENT));
    }

    /**
     * Builder used for minutes.
     */
    public static Duration buildByMinutes(double value) {
        return new Duration((long) (value * MINUTES_COEFFICIENT));
    }

    /**
     * Builder used for hours.
     */
    public static Duration buildByHours(double value) {
        return new Duration((long) (value * HOURS_COEFFICIENT));
    }

    /**
     * Builder used for days.
     */
    public static Duration buildByDays(double value) {
        return new Duration((long) (value * DAYS_COEFFICIENT));
    }

    /**
     * Parses a {@code String} representation of a duration.
     *
     * @param s the string to parse; must not be {@code null}
     * @return a {@code Duration} instance representing the parsed value
     * @throws NullPointerException     if {@code s} is {@code null}
     * @throws IllegalArgumentException if the string does not match the expected pattern
     * @throws IllegalStateException    if the unit is not recognised
     */
    public static Duration valueOf(String s) {
        if (s == null) {
            throw new NullPointerException("null");
        }
        Matcher matcher = DURATION_PATTERN.matcher(s);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.");
        }
        double numericValue = Double.parseDouble(matcher.group(DOUBLE_GROUP));
        String unit = matcher.group(UNIT_GROUP);
        // No unit supplied – default to milliseconds
        if (unit == null) {
            return buildByMilliseconds(numericValue);
        }
        // Normalise unit for case‑insensitive comparison
        String normalized = unit.trim().toLowerCase(Locale.ENGLISH);
        // -----------------------------------------------------------------
        // Millisecond variants
        // -----------------------------------------------------------------
        if (normalized.equals("milli") || normalized.equals("millis") || normalized.equals("millisecond") || normalized.equals("milliseconds")) {
            return buildByMilliseconds(numericValue);
        }
        // -----------------------------------------------------------------
        // Second variants (including French spelling “seconde”)
        // -----------------------------------------------------------------
        if (normalized.equals("second") || normalized.equals("seconds") || normalized.equals("seconde") || normalized.equals("secondes")) {
            return buildBySeconds(numericValue);
        }
        // -----------------------------------------------------------------
        // Minute variants
        // -----------------------------------------------------------------
        if (normalized.equals("minute") || normalized.equals("minutes")) {
            return buildByMinutes(numericValue);
        }
        // -----------------------------------------------------------------
        // Hour variants
        // -----------------------------------------------------------------
        if (normalized.equals("hour") || normalized.equals("hours")) {
            return buildByHours(numericValue);
        }
        // -----------------------------------------------------------------
        // Day variants
        // -----------------------------------------------------------------
        if (normalized.equals("day") || normalized.equals("days")) {
            return buildByDays(numericValue);
        }
        // Unknown unit
        throw new IllegalStateException("Unexpected unit [" + unit + "]");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void shouldParseMillisecondsWhenNoUnitIsProvided() {
//         Duration d = Duration.valueOf("12");
//         assertEquals(12L, d.getMilliseconds());
//     }

//     @Test
//     void shouldParseVariousMillisecondSpellings() {
//         assertEquals(159L, Duration.valueOf("159 milli").getMilliseconds());
//         assertEquals(15L, Duration.valueOf("15 millis").getMilliseconds());
//         assertEquals(8L, Duration.valueOf("8 milliseconds").getMilliseconds());
//         // Fractional value is truncated toward zero when converted to long
//         assertEquals(10L, Duration.valueOf("10.7 millisecond").getMilliseconds());
//     }

//     @Test
//     void shouldParseSecondsAndCaseVariations() {
//         assertEquals(10L * Duration.SECONDS_COEFFICIENT, Duration.valueOf("10 SECOnds").getMilliseconds());
//         assertEquals(12L * Duration.SECONDS_COEFFICIENT, Duration.valueOf("12seconde").getMilliseconds());
//         assertEquals(14L * Duration.SECONDS_COEFFICIENT, Duration.valueOf("14 SECONDES").getMilliseconds());
//         assertEquals(12L * Duration.SECONDS_COEFFICIENT, Duration.valueOf("12second").getMilliseconds());
//         assertEquals(10_700L, Duration.valueOf("10.7 seconds").getMilliseconds());
//     }

//     @Test
//     void shouldParseMinutes() {
//         assertEquals(1L * Duration.MINUTES_COEFFICIENT, Duration.valueOf("1 minute").getMilliseconds());
//         assertEquals(2_200L * Duration.MINUTES_COEFFICIENT, Duration.valueOf("2.2 minutes").getMilliseconds());
//     }

//     @Test
//     void shouldParseHours() {
//         assertEquals(1L * Duration.HOURS_COEFFICIENT, Duration.valueOf("1 hour").getMilliseconds());
//         assertEquals(4_200L * Duration.HOURS_COEFFICIENT, Duration.valueOf("4.2 hours").getMilliseconds());
//     }

//     @Test
//     void shouldParseDays() {
//         assertEquals(5_000L * Duration.DAYS_COEFFICIENT, Duration.valueOf("5 days").getMilliseconds());
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionWhenPatternDoesNotMatch() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("not-a-duration"));
//         assertTrue(ex.getMessage().contains("is not in the expected format"));
//     }

//     @Test
//     void shouldThrowIllegalStateExceptionForUnknownUnit() {
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Duration.valueOf("10 lightyears"));
//         assertTrue(ex.getMessage().contains("Unexpected"));
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validCases")
//     @DisplayName("valueOf should delegate to the correct builder")
//     void shouldDelegateToCorrectBuilder(String input, String expectedBuilder, double expectedValue, String description) {
//         try (MockedStatic<Duration> mocked = mockStatic(Duration.class, CALLS_REAL_METHODS)) {
//             Duration dummyResult = mock(Duration.class);
//             // Stub all builder methods to return the dummy instance.
//             mocked.when(() -> Duration.buildByMilliseconds(anyDouble())).thenReturn(dummyResult);
//             mocked.when(() -> Duration.buildBySeconds(anyDouble())).thenReturn(dummyResult);
//             mocked.when(() -> Duration.buildByMinutes(anyDouble())).thenReturn(dummyResult);
//             mocked.when(() -> Duration.buildByHours(anyDouble())).thenReturn(dummyResult);
//             mocked.when(() -> Duration.buildByDays(anyDouble())).thenReturn(dummyResult);
//             // Execute the method under test.
//             Duration result = Duration.valueOf(input);
//             // Verify that the expected builder was called with the exact value.
//             switch(expectedBuilder) {
//                 case "buildByMilliseconds":
//                     mocked.verify(() -> Duration.buildByMilliseconds(expectedValue));
//                     break;
//                 case "buildBySeconds":
//                     mocked.verify(() -> Duration.buildBySeconds(expectedValue));
//                     break;
//                 case "buildByMinutes":
//                     mocked.verify(() -> Duration.buildByMinutes(expectedValue));
//                     break;
//                 case "buildByHours":
//                     mocked.verify(() -> Duration.buildByHours(expectedValue));
//                     break;
//                 case "buildByDays":
//                     mocked.verify(() -> Duration.buildByDays(expectedValue));
//                     break;
//                 default:
//                     fail("Unexpected builder name: " + expectedBuilder);
//             }
//             // No other builder should have been invoked.
//             mocked.verifyNoMoreInteractions();
//             // The returned instance must be the one supplied by the mocked builder.
//             assertSame(dummyResult, result, "Duration.valueOf should return the instance produced by the builder");
//         }
//     }

//     @Test
//     @DisplayName("null input should raise NullPointerException")
//     void shouldThrowNPEWhenInputIsNull() {
//         assertThrows(NullPointerException.class, () -> Duration.valueOf(null));
//     }

//     @Test
//     @DisplayName("non‑numeric leading part should raise IllegalArgumentException")
//     void shouldThrowIAEWhenNumericPartMissing() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("abc second"));
//         assertTrue(ex.getMessage().contains("is not in the expected format"));
//     }

//     @Test
//     @DisplayName("empty string should raise IllegalArgumentException")
//     void shouldThrowIAEWhenStringIsEmpty() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf(""));
//         assertTrue(ex.getMessage().contains("is not in the expected format"));
//     }

//     @Test
//     @DisplayName("whitespace‑only string should raise IllegalArgumentException")
//     void shouldThrowIAEWhenStringIsOnlyWhitespace() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("   "));
//         assertTrue(ex.getMessage().contains("is not in the expected format"));
//     }

//     @Test
//     @DisplayName("missing numeric value should raise IllegalArgumentException")
//     void shouldThrowIAEWhenNumericValueIsMissing() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("second"));
//         assertTrue(ex.getMessage().contains("is not in the expected format"));
//     }

//     @Test
//     @DisplayName("leading/trailing spaces should raise IllegalArgumentException")
//     void shouldThrowIAEWhenStringHasLeadingOrTrailingSpaces() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf(" 5 second "));
//         assertTrue(ex.getMessage().contains("is not in the expected format"));
//     }

//     @Test
//     @DisplayName("unknown unit should raise IllegalStateException")
//     void shouldThrowISEForUnknownUnit() {
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Duration.valueOf("10 week"));
//         assertTrue(ex.getMessage().contains("Unexpected"));
//     }

//     @Test
//     @DisplayName("pattern not matching should raise IllegalArgumentException")
//     void shouldThrowIAEWhenPatternDoesNotMatch() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("not-a-duration"));
//         assertTrue(ex.getMessage().contains("is not in the expected format"));
//     }
}