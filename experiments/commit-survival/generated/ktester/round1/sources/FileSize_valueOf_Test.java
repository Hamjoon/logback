package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FileSize_valueOf_Test {

    static Stream<Arguments> validWithoutUnitProvider() {
        return Stream.of(arguments("Simple integer without any unit", "123", 123L), arguments("Zero size without unit", "0", 0L), arguments("Leading and trailing whitespace ignored", "   42   ", 42L));
    }

    static Stream<Arguments> validKbProvider() {
        return Stream.of(arguments("Lower‑case KB unit", "1kb", 1L * FileSize.KB_COEFFICIENT), arguments("Upper‑case KB unit", "2KB", 2L * FileSize.KB_COEFFICIENT), arguments("Multiple spaces between number and unit", "3   kb", 3L * FileSize.KB_COEFFICIENT));
    }

    static Stream<Arguments> validMbProvider() {
        return Stream.of(arguments("MB unit multiplied by 1024²", "4mb", 4L * FileSize.MB_COEFFICIENT), arguments("Space before unit and mixed case", "5 MB", 5L * FileSize.MB_COEFFICIENT));
    }

    static Stream<Arguments> validGbProvider() {
        return Stream.of(arguments("GB unit multiplied by 1024³", "6gb", 6L * FileSize.GB_COEFFICIENT), arguments("Mixed case and a space before unit", "7 Gb", 7L * FileSize.GB_COEFFICIENT));
    }

    static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(arguments("Maximum long value without unit", "9223372036854775807", Long.MAX_VALUE), arguments("Multiplication overflow (wrap‑around)", "9223372036854775kb", // expected wraps to Long.MIN_VALUE
        9223372036854775L * FileSize.KB_COEFFICIENT));
    }

    static Stream<Arguments> invalidFormatProvider() {
        return Stream.of(arguments("Empty string", ""), arguments("Whitespace only", "   "), arguments("Non‑numeric input", "abc"), arguments("Decimal numbers not accepted", "12.5kb"), arguments("Negative numbers not accepted", "-5kb"));
    }

    static Stream<Arguments> invalidUnknownUnitProvider() {
        return Stream.of(arguments("Unsupported unit 'tb'", "10tb"), arguments("Unrecognised suffix 'xyz'", "20xyz"));
    }

    static Stream<Arguments> numericOverflowProvider() {
        return Stream.of(arguments("Value exceeds Long.MAX_VALUE", "9223372036854775808"), arguments("Far exceeding numeric part", "18446744073709551615kb"));
    }

    @Test
    @DisplayName("valueOf parses plain number as bytes")
    void valueOf_parsesBytes_whenNoUnitProvided() {
        // given
        String input = "8";
        // when
        FileSize result = FileSize.valueOf(input);
        // then
        assertEquals(8L, result.getSize(), "Size should be interpreted as bytes when no unit is present");
    }

    @Test
    @DisplayName("valueOf parses kilobytes with optional trailing 's'")
    void valueOf_parsesKilobytes_withOptionalPlural() {
        // given
        // various capitalisation / whitespace
        String[] inputs = { "8 kb", "8 kbs", "8KB", "8KBS", "8   kb" };
        for (String input : inputs) {
            // when
            FileSize result = FileSize.valueOf(input);
            // then
            assertEquals(8L * FileSize.KB_COEFFICIENT, result.getSize(), () -> "Input '" + input + "' should be parsed as kilobytes");
        }
    }

    @Test
    @DisplayName("valueOf parses megabytes")
    void valueOf_parsesMegabytes() {
        // given
        String input = "12 mb";
        // when
        FileSize result = FileSize.valueOf(input);
        // then
        assertEquals(12L * FileSize.MB_COEFFICIENT, result.getSize(), "Input should be parsed as megabytes");
    }

    @Test
    @DisplayName("valueOf parses gigabytes with optional trailing 's'")
    void valueOf_parsesGigabytes_withOptionalPlural() {
        // given
        String[] inputs = { "5 GB", "5 GBs", "5gb", "5gbs" };
        for (String input : inputs) {
            // when
            FileSize result = FileSize.valueOf(input);
            // then
            assertEquals(5L * FileSize.GB_COEFFICIENT, result.getSize(), () -> "Input '" + input + "' should be parsed as gigabytes");
        }
    }

    @Test
    @DisplayName("valueOf throws IllegalArgumentException for malformed strings")
    void valueOf_throwsIllegalArgumentException_forInvalidFormat() {
        // given
        String[] badInputs = { // empty string
        "", // whitespace only
        "   ", // non‑numeric
        "abc", // unsupported unit
        "10 tb", // extra trailing characters
        "10kb extra", // null reference (will cause NPE before matcher)
        null };
        for (String input : badInputs) {
            // when / then
            if (input == null) {
                assertThrows(NullPointerException.class, () -> FileSize.valueOf(input), "Null input should result in NullPointerException");
            } else {
                assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf(input), () -> "Input '" + input + "' should be considered invalid");
            }
        }
    }

    @Test
    @DisplayName("valueOf throws IllegalStateException for unexpected unit")
    void valueOf_throwsIllegalStateException_forUnexpectedUnit() {
        // given
        // 'tb' is not among the allowed units
        String input = "10 tb";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf(input), "Unsupported unit should trigger IllegalArgumentException");
    }

    // ---------- Valid inputs without unit ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validWithoutUnitProvider")
    @DisplayName("Valid inputs without unit are parsed as bytes")
    void valueOf_validWithoutUnit(String description, String input, long expectedSize) {
        FileSize result = FileSize.valueOf(input);
        assertEquals(expectedSize, result.getSize(), () -> "Failed for case: " + description);
    }

    // ---------- Valid inputs with KB ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validKbProvider")
    @DisplayName("Valid inputs with KB unit")
    void valueOf_validKb(String description, String input, long expectedSize) {
        FileSize result = FileSize.valueOf(input);
        assertEquals(expectedSize, result.getSize(), () -> "Failed for case: " + description);
    }

    // ---------- Valid inputs with MB ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validMbProvider")
    @DisplayName("Valid inputs with MB unit")
    void valueOf_validMb(String description, String input, long expectedSize) {
        FileSize result = FileSize.valueOf(input);
        assertEquals(expectedSize, result.getSize(), () -> "Failed for case: " + description);
    }

    // ---------- Valid inputs with GB ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validGbProvider")
    @DisplayName("Valid inputs with GB unit")
    void valueOf_validGb(String description, String input, long expectedSize) {
        FileSize result = FileSize.valueOf(input);
        assertEquals(expectedSize, result.getSize(), () -> "Failed for case: " + description);
    }

    // ---------- Boundary numeric values ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryValuesProvider")
    @DisplayName("Boundary numeric values")
    void valueOf_boundaryValues(String description, String input, long expectedSize) {
        FileSize result = FileSize.valueOf(input);
        assertEquals(expectedSize, result.getSize(), () -> "Failed for case: " + description);
    }

    // ---------- Invalid inputs – format errors ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidFormatProvider")
    @DisplayName("Invalid inputs – format errors")
    void valueOf_invalidFormat(String description, String input) {
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf(input), () -> "Expected IllegalArgumentException for case: " + description);
    }

    // ---------- Invalid inputs – unknown unit ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidUnknownUnitProvider")
    @DisplayName("Invalid inputs – unknown unit")
    void valueOf_invalidUnknownUnit(String description, String input) {
        assertThrows(IllegalStateException.class, () -> FileSize.valueOf(input), () -> "Expected IllegalStateException for case: " + description);
    }

    // ---------- Null input handling ----------
    @Test
    @DisplayName("Null input results in NullPointerException")
    void valueOf_nullInput() {
        assertThrows(NullPointerException.class, () -> FileSize.valueOf(null), "Passing null should throw NullPointerException");
    }

    // ---------- Numeric parsing overflow ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericOverflowProvider")
    @DisplayName("Numeric parsing overflow")
    void valueOf_numericOverflow(String description, String input) {
        assertThrows(NumberFormatException.class, () -> FileSize.valueOf(input), () -> "Expected NumberFormatException for case: " + description);
    }
}
