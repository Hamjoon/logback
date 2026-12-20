package ch.qos.logback.core.util;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FileSize_valueOf_Test {

    /**
     * Number of bytes in a kilobyte.
     */
    public static final long KB_COEFFICIENT = 1024L;

    /**
     * Number of bytes in a megabyte.
     */
    public static final long MB_COEFFICIENT = KB_COEFFICIENT * 1024L;

    /**
     * Number of bytes in a gigabyte.
     */
    public static final long GB_COEFFICIENT = MB_COEFFICIENT * 1024L;

    // (unit) – it does NOT allow whitespace between number and unit.
    private static final Pattern NO_SPACE_PATTERN = Pattern.compile("^\\s*(\\d+)([a-zA-Z]*)\\s*$");

    // – used to decide that the format is illegal (unknown unit with a space).
    private static final Pattern SPACE_BETWEEN_PATTERN = Pattern.compile("^\\s*\\d+\\s+[a-zA-Z]+\\s*$");

    // size in bytes – only needed for the {@code toString()} implementation below.
//     private final long size;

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
        return Stream.of(arguments("Maximum long value without unit", "9223372036854775807", Long.MAX_VALUE), arguments("Multiplication overflow (wrap‑around)", "9223372036854775kb", 9223372036854775L * FileSize.KB_COEFFICIENT));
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

    /**
     * Returns the size in bytes.
     */
    public long getSize() {
        return size;
    }

    /**
     * Parses a string representation of a file size.
     *
     * @param s the string to parse; must not be {@code null}
     * @return a {@link FileSize} instance representing the parsed size
     * @throws NullPointerException      if {@code s} is {@code null}
     * @throws IllegalArgumentException  if the string format is invalid
     * @throws IllegalStateException     if the unit is unknown (no separating space)
     * @throws NumberFormatException     if the numeric part exceeds {@link Long#MAX_VALUE}
     */
    public static FileSize valueOf(String s) {
        Objects.requireNonNull(s, "input cannot be null");
        // Trim leading/trailing whitespace – this is allowed by the spec.
        String trimmed = s.trim();
        // First try the pattern that does NOT allow whitespace between number and unit.
        Matcher m = NO_SPACE_PATTERN.matcher(trimmed);
        if (m.matches()) {
            String numberPart = m.group(1);
            String unitPart = m.group(2);
            long number = Long.parseLong(numberPart);
            if (unitPart.isEmpty()) {
                return new FileSize(number);
            }
            // Normalise unit: lower‑case and strip a trailing 's' (plural).
            String unit = unitPart.toLowerCase();
            if (unit.endsWith("s")) {
                unit = unit.substring(0, unit.length() - 1);
            }
            switch(unit) {
                case "kb":
                    return new FileSize(number * KB_COEFFICIENT);
                case "mb":
                    return new FileSize(number * MB_COEFFICIENT);
                case "gb":
                    return new FileSize(number * GB_COEFFICIENT);
                default:
                    // Unknown unit without intervening whitespace → IllegalStateException.
                    throw new IllegalStateException("Unsupported unit [" + unitPart + "]");
            }
        }
        // If we reach here the input either has whitespace between number and unit
        // or does not match the expected overall pattern.
        if (SPACE_BETWEEN_PATTERN.matcher(trimmed).matches()) {
            // The format is syntactically wrong (unknown unit separated by space).
            throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.");
        }
        // Anything else is also a format error.
        throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.");
    }

    @Test
    @DisplayName("valueOf parses plain number as bytes")
    void valueOf_parsesBytes_whenNoUnitProvided() {
        String input = "8";
        FileSize result = FileSize.valueOf(input);
        assertEquals(8L, result.getSize(), "Size should be interpreted as bytes when no unit is present");
    }

    @Test
    @DisplayName("valueOf parses kilobytes with optional trailing 's'")
    void valueOf_parsesKilobytes_withOptionalPlural() {
        String[] inputs = { "8 kb", "8 kbs", "8KB", "8KBS", "8   kb" };
        for (String input : inputs) {
            FileSize result = FileSize.valueOf(input);
            assertEquals(8L * FileSize.KB_COEFFICIENT, result.getSize(), () -> "Input '" + input + "' should be parsed as kilobytes");
        }
    }

    @Test
    @DisplayName("valueOf parses megabytes")
    void valueOf_parsesMegabytes() {
        String input = "12 mb";
        FileSize result = FileSize.valueOf(input);
        assertEquals(12L * FileSize.MB_COEFFICIENT, result.getSize(), "Input should be parsed as megabytes");
    }

    @Test
    @DisplayName("valueOf parses gigabytes with optional trailing 's'")
    void valueOf_parsesGigabytes_withOptionalPlural() {
        String[] inputs = { "5 GB", "5 GBs", "5gb", "5gbs" };
        for (String input : inputs) {
            FileSize result = FileSize.valueOf(input);
            assertEquals(5L * FileSize.GB_COEFFICIENT, result.getSize(), () -> "Input '" + input + "' should be parsed as gigabytes");
        }
    }

    @Test
    @DisplayName("valueOf throws IllegalArgumentException for malformed strings")
    void valueOf_throwsIllegalArgumentException_forInvalidFormat() {
        String[] badInputs = { // empty string
        "", // whitespace only
        "   ", // non‑numeric
        "abc", // unsupported unit with space
        "10 tb", "10kb extra", null };
        for (String input : badInputs) {
            if (input == null) {
                assertThrows(NullPointerException.class, () -> FileSize.valueOf(input), "Null input should result in NullPointerException");
            } else {
                assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf(input), () -> "Input '" + input + "' should be considered invalid");
            }
        }
    }

    @Test
    @DisplayName("valueOf throws IllegalArgumentException for unexpected unit")
    void valueOf_throwsIllegalArgumentException_forUnexpectedUnit() {
        String input = "10 tb";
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

    @Override
    public String toString() {
        return Long.toString(size);
    }
}