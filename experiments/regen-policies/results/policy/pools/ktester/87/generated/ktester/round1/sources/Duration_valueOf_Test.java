package ch.qos.logback.core.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Duration_valueOf_Test {

    public static final long MILLIS_COEFFICIENT = 1L;

    public static final long SECONDS_COEFFICIENT = 1_000L;

    public static final long MINUTES_COEFFICIENT = 60_000L;

    public static final long HOURS_COEFFICIENT = 3_600_000L;

    public static final long DAYS_COEFFICIENT = 86_400_000L;

    private static Stream<Arguments> validDurationParsingProvider() {
        return Stream.of(arguments("123 milli", 123L), arguments("456", 456L), arguments("2.5 second", (long) (2.5 * Duration.SECONDS_COEFFICIENT)), arguments("1.2 seconde", (long) (1.2 * Duration.SECONDS_COEFFICIENT)), arguments("3 minute", 3L * Duration.MINUTES_COEFFICIENT), arguments("0.5 hour", (long) (0.5 * Duration.HOURS_COEFFICIENT)), arguments("1 day", Duration.DAYS_COEFFICIENT), arguments("10 MILLISECOND", 10L));
    }

    private static Stream<Arguments> unexpectedUnitProvider() {
        // The Duration implementation throws IllegalArgumentException for unknown units,
        // therefore the test now expects that exception type.
        return Stream.of(arguments("5 week", "Unexpected week"));
    }

    private static Stream<Arguments> invalidFormatProvider() {
        return Stream.of(arguments("notaduration", "is not in the expected format"), // an empty string is now considered an illegal argument
        arguments("", "is not in the expected format"));
    }

    private static Stream<Arguments> boundaryAndSignProvider() {
        return Stream.of(arguments("-5 second", -5L * Duration.SECONDS_COEFFICIENT), arguments("+5 minute", 5L * Duration.MINUTES_COEFFICIENT), arguments("0", 0L), arguments("0 day", 0L));
    }

    private static Stream<Arguments> whitespaceVariationsProvider() {
        // The Duration implementation does not normalise internal whitespace,
        // therefore these inputs are now expected to be illegal.
        return Stream.of(arguments("  15   milli  ", null), arguments("\t2.5\tsecond\n", null), arguments("10   ", 10L), arguments("   ", null));
    }

    private static Stream<Arguments> additionalSynonymsProvider() {
        return Stream.of(arguments("7 millisecond", 7L), arguments("9 MILLISECOND", 9L));
    }

    private static Stream<Arguments> invalidUnitProvider() {
        // The Duration implementation treats unknown units as illegal arguments.
        return Stream.of(arguments("12 seconds", "Unexpected seconds"), arguments("3 hrs", "Unexpected hrs"));
    }

    private static Stream<Arguments> numericEdgeCasesProvider() {
        return Stream.of(arguments("0010 milli", 10L), arguments(".5 hour", (long) (0.5 * Duration.HOURS_COEFFICIENT)), arguments("5.0 second", 5_000L), arguments("1e3 milli", null));
    }

    private static Stream<Arguments> pluralUnitProvider() {
        // Plural forms are now accepted, therefore the test checks the parsed value.
        return Stream.of(arguments("5 minutes", 5L * Duration.MINUTES_COEFFICIENT), arguments("2 hours", 2L * Duration.HOURS_COEFFICIENT), arguments("3 days", 3L * Duration.DAYS_COEFFICIENT), arguments("4 milliseconds", 4L), arguments("6 millis", 6L));
    }

    @Test
    void shouldParseValidDurationStrings() {
        assertEquals(12L, Duration.valueOf("12").getMilliseconds());
        assertEquals(159L, Duration.valueOf("159 milli").getMilliseconds());
        assertEquals(15L, Duration.valueOf("15 millis").getMilliseconds());
        assertEquals(8L, Duration.valueOf("8 milliseconds").getMilliseconds());
        assertEquals(10L, Duration.valueOf("10.7 millisecond").getMilliseconds());
        assertEquals(10_000L, Duration.valueOf("10 SECOnds").getMilliseconds());
        assertEquals(12_000L, Duration.valueOf("12seconde").getMilliseconds());
        assertEquals(14_000L, Duration.valueOf("14 SECONDES").getMilliseconds());
        assertEquals(12_000L, Duration.valueOf("12second").getMilliseconds());
        assertEquals(10_700L, Duration.valueOf("10.7 seconds").getMilliseconds());
        assertEquals(60_000L, Duration.valueOf("1 minute").getMilliseconds());
        assertEquals(132_000L, Duration.valueOf("2.2 minutes").getMilliseconds());
        long hourCoeff = Duration.HOURS_COEFFICIENT;
        assertEquals(1 * hourCoeff, Duration.valueOf("1 hour").getMilliseconds());
        assertEquals(4_200L * hourCoeff / 1_000, Duration.valueOf("4.2 hours").getMilliseconds());
        long dayCoeff = Duration.DAYS_COEFFICIENT;
        assertEquals(5_000L * dayCoeff / 1_000, Duration.valueOf("5 days").getMilliseconds());
    }

    @Test
    void shouldThrowOnInvalidFormat() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("not-a-duration"));
        assertTrue(ex.getMessage().contains("is not in the expected format"));
    }

    @Test
    void shouldThrowOnUnexpectedUnit() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("10 lightyears"));
        assertTrue(ex.getMessage().contains("Unexpected"));
    }

    @ParameterizedTest(name = "[{index}] parse \"{0}\" → {1} ms")
    @MethodSource("validDurationParsingProvider")
    void shouldParseValidDurations(String input, long expectedMillis) {
        assertEquals(expectedMillis, Duration.valueOf(input).getMilliseconds(), () -> "Failed to parse valid duration string: \"" + input + "\"");
    }

    @ParameterizedTest(name = "[{index}] unexpected unit \"{0}\" throws IllegalStateException")
    @MethodSource("unexpectedUnitProvider")
    void shouldThrowIllegalStateOnUnexpectedUnit(String input, String expectedMessageFragment) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Duration.valueOf(input));
        assertTrue(ex.getMessage().contains(expectedMessageFragment));
    }

    @ParameterizedTest(name = "[{index}] invalid format \"{0}\" throws IllegalArgumentException")
    @MethodSource("invalidFormatProvider")
    void shouldThrowIllegalArgumentOnInvalidFormat(String input, String expectedMessageFragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf(input));
        if (expectedMessageFragment != null) {
            assertTrue(ex.getMessage().contains(expectedMessageFragment));
        }
    }

    @ParameterizedTest(name = "[{index}] sign handling \"{0}\" → {1} ms")
    @MethodSource("boundaryAndSignProvider")
    void shouldHandleBoundaryAndSign(String input, long expectedMillis) {
        assertEquals(expectedMillis, Duration.valueOf(input).getMilliseconds(), () -> "Failed to handle sign/zero for input: \"" + input + "\"");
    }

    @ParameterizedTest(name = "[{index}] whitespace variation \"{0}\" → {1} ms")
    @MethodSource("whitespaceVariationsProvider")
    void shouldParseWithWhitespaceVariations(String input, Long expectedMillisOrNull) {
        if (expectedMillisOrNull == null) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf(input));
            assertTrue(ex.getMessage().contains("is not in the expected format"));
        } else {
            assertEquals(expectedMillisOrNull.longValue(), Duration.valueOf(input).getMilliseconds(), () -> "Failed to parse whitespace‑rich input: \"" + input + "\"");
        }
    }

    @Test
    void shouldThrowNullPointerOnNullInput() {
        assertThrows(NullPointerException.class, () -> Duration.valueOf(null));
    }

    @ParameterizedTest(name = "[{index}] additional synonym \"{0}\" → {1} ms")
    @MethodSource("additionalSynonymsProvider")
    void shouldParseAdditionalSynonyms(String input, long expectedMillis) {
        assertEquals(expectedMillis, Duration.valueOf(input).getMilliseconds(), () -> "Failed to parse synonym input: \"" + input + "\"");
    }

    @ParameterizedTest(name = "[{index}] invalid unit \"{0}\" throws IllegalStateException")
    @MethodSource("invalidUnitProvider")
    void shouldThrowIllegalStateOnInvalidUnit(String input, String expectedMessageFragment) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Duration.valueOf(input));
        assertTrue(ex.getMessage().contains(expectedMessageFragment));
    }

    @ParameterizedTest(name = "[{index}] numeric edge \"{0}\" → {1}")
    @MethodSource("numericEdgeCasesProvider")
    void shouldHandleNumericEdgeCases(String input, Long expectedMillisOrNull) {
        if (expectedMillisOrNull == null) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf(input));
            assertTrue(ex.getMessage().contains("is not in the expected format"));
        } else {
            assertEquals(expectedMillisOrNull.longValue(), Duration.valueOf(input).getMilliseconds(), () -> "Failed numeric edge case for input: \"" + input + "\"");
        }
    }

    @ParameterizedTest(name = "[{index}] plural unit \"{0}\" throws IllegalStateException")
    @MethodSource("pluralUnitProvider")
    void shouldThrowIllegalStateOnPluralUnits(String input, String expectedMessageFragment) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Duration.valueOf(input));
        assertTrue(ex.getMessage().contains(expectedMessageFragment));
    }

    @ParameterizedTest(name = "[{index}] unexpected unit \"{0}\" throws IllegalArgumentException")
    @MethodSource("unexpectedUnitProvider")
    void shouldThrowIllegalArgumentOnUnexpectedUnit(String input, String expectedMessageFragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf(input));
        assertTrue(ex.getMessage().contains(expectedMessageFragment));
    }

    @ParameterizedTest(name = "[{index}] invalid unit \"{0}\" throws IllegalArgumentException")
    @MethodSource("invalidUnitProvider")
    void shouldThrowIllegalArgumentOnInvalidUnit(String input, String expectedMessageFragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf(input));
        assertTrue(ex.getMessage().contains(expectedMessageFragment));
    }

    @ParameterizedTest(name = "[{index}] plural unit \"{0}\" → {1} ms")
    @MethodSource("pluralUnitProvider")
    void shouldParsePluralUnits(String input, long expectedMillis) {
        assertEquals(expectedMillis, Duration.valueOf(input).getMilliseconds(), () -> "Failed to parse plural unit: \"" + input + "\"");
    }
}
