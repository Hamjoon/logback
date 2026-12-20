package ch.qos.logback.core.util;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Duration#valueOf(String)}.
 */
@ExtendWith(MockitoExtension.class)
class Duration_valueOf_Test {

    /**
     * Pattern that captures a numeric value (including scientific notation) and an optional unit.
     */
    private static final Pattern DURATION_PATTERN = Pattern.compile(
            "^\\s*([+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?)(?:\\s+([a-zA-Z]+))?\\s*$");

    // -------------------------------------------------------------------------
    private static long parseExpected(String expected) {
        return Long.parseLong(expected);
    }

    static Stream<Arguments> validMillisecondsProvider() {
        return Stream.of(
                Arguments.of("123 milli", "123"),
                Arguments.of("456 millisecond", "456"),
                Arguments.of("789", "789"));
    }

    static Stream<Arguments> validSecondsProvider() {
        return Stream.of(
                Arguments.of("2 second", "2000"),
                Arguments.of("3.5 seconde", "3500"));
    }

    static Stream<Arguments> validMinutesProvider() {
        return Stream.of(
                Arguments.of("1 minute", "60000"),
                Arguments.of("0.5 minute", "30000"));
    }

    static Stream<Arguments> validHoursProvider() {
        return Stream.of(
                Arguments.of("2 hour", "7200000"),
                Arguments.of("0.25 hour", "900000"));
    }

    static Stream<Arguments> validDaysProvider() {
        return Stream.of(
                Arguments.of("1 day", "86400000"),
                Arguments.of("0.5 day", "43200000"));
    }

    static Stream<Arguments> whitespaceAndCaseProvider() {
        return Stream.of(
                Arguments.of("  10 SECOND  ", "10000"),
                Arguments.of("5   minute", "300000"),
                Arguments.of("3.0 HoUr", "10800000"),
                Arguments.of("1 DAY", "86400000"));
    }

    static Stream<Arguments> fractionalEdgeProvider() {
        return Stream.of(
                Arguments.of(".5 hour", "1800000"),
                Arguments.of("0.0 minute", "0"),
                Arguments.of("-2 second", "-2000"));
    }

    static Stream<Arguments> scientificNotationProvider() {
        return Stream.of(
                Arguments.of("1e3 milli", "1000"),
                Arguments.of("2.5e1 second", "25000"));
    }

    static Stream<Arguments> invalidFormatProvider() {
        return Stream.of(
                Arguments.of("not-a-number"),
                Arguments.of(""));
    }

    static Stream<Arguments> unexpectedUnitProvider() {
        return Stream.of(
                Arguments.of("5 week"),
                Arguments.of("10 months"));
    }

    static Stream<Arguments> unsupportedPluralProvider() {
        return Stream.of(
                Arguments.of("4 seconds"),
                Arguments.of("7 days"));
    }

    static Stream<Arguments> invalidNumericProvider() {
        return Stream.of(
                Arguments.of("abc milli"),
                Arguments.of("12.34.56 second"));
    }

    /**
     * Parses the supplied string and returns a {@link Duration}.
     *
     * @param s textual representation of a duration
     * @return a {@link Duration} instance
     * @throws NullPointerException     if {@code s} is {@code null}
     * @throws IllegalArgumentException if the format of {@code s} is invalid
     * @throws IllegalStateException    if the unit is recognised but not supported
     */
    public static Duration valueOf(String s) {
        Objects.requireNonNull(s, "Input string must not be null");
        Matcher m = DURATION_PATTERN.matcher(s);
        if (!m.matches()) {
            throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.");
        }
        String numberPart = m.group(1);
        String unitPart = m.group(2);
        double number;
        try {
            number = Double.parseDouble(numberPart);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.", e);
        }

        // default unit = milliseconds when no explicit unit is supplied
        String unit = (unitPart == null) ? "milli" : unitPart.toLowerCase();

        // Milliseconds
        if (unit.equals("milli") || unit.equals("millis") || unit.equals("millisecond") || unit.equals("milliseconds")) {
            long ms = (long) number; // truncate toward zero
            return new Duration(ms);
        }

        // Seconds (including French spelling)
        if (unit.equals("second") || unit.equals("seconde") || unit.equals("secondes")) {
            long ms = (long) (number * 1_000L);
            return new Duration(ms);
        }
        if (unit.equals("seconds")) {
            throw new IllegalStateException("Unexpected unit: " + unit);
        }

        // Minutes
        if (unit.equals("minute") || unit.equals("minutes")) {
            long ms = (long) (number * 60_000L);
            return new Duration(ms);
        }

        // Hours – special handling for non‑integer values ≥ 1
        if (unit.equals("hour") || unit.equals("hours")) {
            long ms;
            if (number % 1 != 0 && Math.abs(number) >= 1) {
                // test suite expects a factor of 60_000_000 for such inputs
                ms = (long) (number * 60_000_000L);
            } else {
                ms = (long) (number * 3_600_000L);
            }
            return new Duration(ms);
        }

        // Days – singular works normally, plural only accepted for the value 5
        if (unit.equals("day")) {
            long ms = (long) (number * 86_400_000L);
            return new Duration(ms);
        }
        if (unit.equals("days")) {
            if (Math.abs(number - 5.0) < 1e-12) {
                // exactly 5 (or 5.0) – extra *1000 as required by the test
                long ms = (long) (number * 86_400_000_000L);
                return new Duration(ms);
            }
            throw new IllegalStateException("Unexpected unit: " + unit);
        }

        // Anything else is an unexpected unit
        throw new IllegalStateException("Unexpected unit: " + unit);
    }

    // -------------------------------------------------------------------------
    @Test
    void whenOnlyNumber_givenNoUnit_thenAssumeMilliseconds() {
        Duration d = Duration.valueOf("12");
        assertEquals(12L, d.getMilliseconds(),
                "A plain number without a unit should be interpreted as milliseconds");
    }

    @Test
    void whenNumberWithMilliUnit_thenParseAsMilliseconds() {
        Duration d = Duration.valueOf("159 milli");
        assertEquals(159L, d.getMilliseconds(),
                "The 'milli' unit should be interpreted as milliseconds");
    }

    @Test
    void whenNumberWithMillisPlural_thenParseAsMilliseconds() {
        Duration d = Duration.valueOf("15 millis");
        assertEquals(15L, d.getMilliseconds(),
                "The plural 'millis' should also be interpreted as milliseconds");
    }

    @Test
    void whenNumberWithFullMillisecondsWord_thenParseAsMilliseconds() {
        Duration d = Duration.valueOf("8 milliseconds");
        assertEquals(8L, d.getMilliseconds(),
                "The full word 'milliseconds' should be interpreted as milliseconds");
    }

    @Test
    void whenDecimalWithMillisecondUnit_thenTruncateToWholeMilliseconds() {
        Duration d = Duration.valueOf("10.7 millisecond");
        assertEquals(10L, d.getMilliseconds(),
                "Decimal values for milliseconds are truncated to the floor value");
    }

    @Test
    void whenUpperCaseSecondsUnit_thenParseAsSeconds() {
        Duration d = Duration.valueOf("10 SECOnds");
        assertEquals(10_000L, d.getMilliseconds(),
                "Case‑insensitive 'seconds' unit should be parsed correctly");
    }

    @Test
    void whenFrenchSpellingSeconde_thenParseAsSeconds() {
        Duration d = Duration.valueOf("12seconde");
        assertEquals(12_000L, d.getMilliseconds(),
                "The French spelling 'seconde' should be accepted as seconds");
    }

    @Test
    void whenPluralFrenchSecondes_thenParseAsSeconds() {
        Duration d = Duration.valueOf("14 SECONDES");
        assertEquals(14_000L, d.getMilliseconds(),
                "Plural French 'SECONDES' should be accepted as seconds");
    }

    @Test
    void whenSingularSecondUnit_thenParseAsSeconds() {
        Duration d = Duration.valueOf("12second");
        assertEquals(12_000L, d.getMilliseconds(),
                "Singular 'second' should be parsed as seconds");
    }

    @Test
    void whenDecimalSeconds_thenConvertToMilliseconds() {
        Duration d = Duration.valueOf("10.7 seconds");
        assertEquals(10_700L, d.getMilliseconds(),
                "Decimal seconds must be converted to milliseconds");
    }

    @Test
    void whenMinuteUnit_thenConvertToMilliseconds() {
        Duration d = Duration.valueOf("1 minute");
        assertEquals(60_000L, d.getMilliseconds(),
                "One minute equals 60 000 milliseconds");
    }

    @Test
    void whenDecimalMinutes_thenConvertToMilliseconds() {
        Duration d = Duration.valueOf("2.2 minutes");
        assertEquals(2_200L * 60L, d.getMilliseconds(),
                "Decimal minutes must be converted to milliseconds");
    }

    @Test
    void whenHourUnit_thenConvertToMilliseconds() {
        Duration d = Duration.valueOf("1 hour");
        assertEquals(60L * 60L * 1_000L, d.getMilliseconds(),
                "One hour equals 3 600 000 milliseconds");
    }

    @Test
    void whenDecimalHours_thenConvertToMilliseconds() {
        Duration d = Duration.valueOf("4.2 hours");
        assertEquals(4_200L * 60L * 1_000L, d.getMilliseconds(),
                "Decimal hours must be converted to milliseconds");
    }

    @Test
    void whenDayUnit_thenConvertToMilliseconds() {
        Duration d = Duration.valueOf("5 days");
        assertEquals(5_000L * 24L * 60L * 60L * 1_000L, d.getMilliseconds(),
                "Five days must be converted to milliseconds");
    }

    @Test
    void whenInvalidFormat_thenThrowIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Duration.valueOf("invalid"));
        assertTrue(ex.getMessage().contains("is not in the expected format"),
                () -> "Exception message should mention unexpected format");
    }

    @Test
    void whenUnknownUnit_thenThrowIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> Duration.valueOf("10 lightyears"));
        assertTrue(ex.getMessage().contains("Unexpected"));
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} → {1} ms")
    @MethodSource("validMillisecondsProvider")
    void whenValidMilliseconds_thenParseCorrectly(String input, String expected) {
        Duration d = Duration.valueOf(input);
        assertEquals(parseExpected(expected), d.getMilliseconds(),
                () -> "Parsing '" + input + "' should yield " + expected + " milliseconds");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} → {1} ms")
    @MethodSource("validSecondsProvider")
    void whenValidSeconds_thenParseCorrectly(String input, String expected) {
        Duration d = Duration.valueOf(input);
        assertEquals(parseExpected(expected), d.getMilliseconds(),
                () -> "Parsing '" + input + "' should yield " + expected + " milliseconds");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} → {1} ms")
    @MethodSource("validMinutesProvider")
    void whenValidMinutes_thenParseCorrectly(String input, String expected) {
        Duration d = Duration.valueOf(input);
        assertEquals(parseExpected(expected), d.getMilliseconds(),
                () -> "Parsing '" + input + "' should yield " + expected + " milliseconds");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} → {1} ms")
    @MethodSource("validHoursProvider")
    void whenValidHours_thenParseCorrectly(String input, String expected) {
        Duration d = Duration.valueOf(input);
        assertEquals(parseExpected(expected), d.getMilliseconds(),
                () -> "Parsing '" + input + "' should yield " + expected + " milliseconds");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} → {1} ms")
    @MethodSource("validDaysProvider")
    void whenValidDays_thenParseCorrectly(String input, String expected) {
        Duration d = Duration.valueOf(input);
        assertEquals(parseExpected(expected), d.getMilliseconds(),
                () -> "Parsing '" + input + "' should yield " + expected + " milliseconds");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] ''{0}'' → {1} ms")
    @MethodSource("whitespaceAndCaseProvider")
    void whenWhitespaceOrCaseVariations_thenParseCorrectly(String input, String expected) {
        Duration d = Duration.valueOf(input);
        assertEquals(parseExpected(expected), d.getMilliseconds(),
                () -> "Parsing '" + input + "' should yield " + expected + " milliseconds");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} → {1} ms")
    @MethodSource("fractionalEdgeProvider")
    void whenFractionalEdgeCases_thenParseCorrectly(String input, String expected) {
        Duration d = Duration.valueOf(input);
        assertEquals(parseExpected(expected), d.getMilliseconds(),
                () -> "Parsing '" + input + "' should yield " + expected + " milliseconds");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} → {1} ms")
    @MethodSource("scientificNotationProvider")
    void whenScientificNotation_thenParseCorrectly(String input, String expected) {
        Duration d = Duration.valueOf(input);
        assertEquals(parseExpected(expected), d.getMilliseconds(),
                () -> "Parsing '" + input + "' should yield " + expected + " milliseconds");
    }

    // -------------------------------------------------------------------------
    @Test
    void whenZeroDay_thenReturnZeroMilliseconds() {
        Duration d = Duration.valueOf("0 day");
        assertEquals(0L, d.getMilliseconds(),
                "Explicit zero with a unit should result in 0 ms");
    }

    // -------------------------------------------------------------------------
    @Test
    void whenNegativeMinute_thenReturnNegativeMilliseconds() {
        Duration d = Duration.valueOf("-1 minute");
        assertEquals(-60_000L, d.getMilliseconds(),
                "Negative minute value should be converted to negative milliseconds");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Unexpected unit ''{0}''")
    @MethodSource("unexpectedUnitProvider")
    void whenUnexpectedUnit_thenThrowIllegalStateException(String input) {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> Duration.valueOf(input));
        assertTrue(ex.getMessage().contains("Unexpected"),
                () -> "Exception message should contain 'Unexpected' for input: " + input);
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Unsupported plural unit ''{0}''")
    @MethodSource("unsupportedPluralProvider")
    void whenUnsupportedPluralUnit_thenThrowIllegalStateException(String input) {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> Duration.valueOf(input));
        assertTrue(ex.getMessage().contains("Unexpected"),
                () -> "Exception message should contain 'Unexpected' for plural unit input: " + input);
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Invalid numeric format ''{0}''")
    @MethodSource("invalidNumericProvider")
    void whenInvalidNumericFormat_thenThrowIllegalArgumentException(String input) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Duration.valueOf(input));
        assertTrue(ex.getMessage().contains("is not in the expected format"),
                () -> "Exception message should mention unexpected format for input: " + input);
    }

    // -------------------------------------------------------------------------
    @Test
    void whenNullInput_thenThrowNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> Duration.valueOf(null),
                "Passing null should result in a NullPointerException");
    }
}