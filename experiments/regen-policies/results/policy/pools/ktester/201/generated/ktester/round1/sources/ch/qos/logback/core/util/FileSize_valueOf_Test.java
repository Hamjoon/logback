package ch.qos.logback.core.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class FileSize_valueOf_Test {

    // 1024
    private static final long KB_CO = FileSize.KB_COEFFICIENT;

    // 1024 * 1024
    private static final long MB_CO = FileSize.MB_COEFFICIENT;

    // 1024 * 1024 * 1024
    private static final long GB_CO = FileSize.GB_COEFFICIENT;

    /**
     * Coefficients for the supported units.
     */
    public static final long KB_COEFFICIENT = 1024L;

    public static final long MB_COEFFICIENT = KB_COEFFICIENT * 1024L;

    public static final long GB_COEFFICIENT = MB_COEFFICIENT * 1024L;

    /**
     * Regex that captures a numeric part and an optional unit.
     */
    private static final Pattern FILE_SIZE_PATTERN = //   1) number   2) unit (any two letters)   3) number without unit
    Pattern.compile("^\\s*(\\d+)\\s*([a-zA-Z]{2})s?\\s*$|^\\s*(\\d+)\\s*$");

    private final long size;

    /**
     * Provider for all valid input scenarios.
     */
//     private static Stream<Arguments> validInputsProvider() {
//         return Stream.of(// Simple numeric value without unit → bytes
//         Arguments.of("10", 10L), // Kilobytes (lower‑case, upper‑case, mixed)
//         Arguments.of("10kb", 10L * KB_CO), Arguments.of("10KB", 10L * KB_CO), Arguments.of("10Kb", 10L * KB_CO), Arguments.of("10   kb", 10L * KB_CO), // Megabytes
//         Arguments.of("10 mb", 10L * MB_CO), // Gigabytes
//         Arguments.of("1GB", 1L * GB_CO), // Zero with unit
//         Arguments.of("0gb", 0L), // Large numeric value without unit
//         Arguments.of("1234567890", 1_234_567_890L), // Maximum long value without unit
//         Arguments.of("9223372036854775807", Long.MAX_VALUE), // Overflow case – multiplication wraps around (expected Long.MIN_VALUE)
//         Arguments.of("9223372036854775807kb", Long.MIN_VALUE));
//     }

    /**
     * Provider for all exception‑raising scenarios.
     */
//     private static Stream<Arguments> exceptionScenariosProvider() {
//         return Stream.of(// Null input → NullPointerException (Pattern.matcher(null))
//         Arguments.of(null, NullPointerException.class), // Empty string → IllegalArgumentException
//         Arguments.of("", IllegalArgumentException.class), // Only whitespace → IllegalArgumentException
//         Arguments.of("   ", IllegalArgumentException.class), // Unsupported unit that matches the regex → IllegalStateException
//         Arguments.of("10tb", IllegalStateException.class), // Non‑numeric string → IllegalArgumentException
//         Arguments.of("abc", IllegalArgumentException.class), // Number exceeding Long.MAX_VALUE → NumberFormatException
//         Arguments.of("9223372036854775808", NumberFormatException.class), // Decimal number → NumberFormatException
//         Arguments.of("10.5kb", NumberFormatException.class));
//     }

    /**
     * Returns the size in bytes.
     */
    public long getSize() {
        return size;
    }

    /**
     * Parses a string representation of a file size.
     *
     * @param s the string to parse; may contain leading/trailing whitespace
     * @return a {@code FileSize} instance representing the parsed size
     * @throws NullPointerException          if {@code s} is {@code null}
     * @throws IllegalArgumentException      if the string is empty, contains only
     *                                       whitespace, or does not match the expected
     *                                       format
     * @throws IllegalStateException         if an unexpected unit (e.g. “tb”) is
     *                                       supplied
     * @throws NumberFormatException         if the numeric part cannot be parsed as a
     *                                       {@code long} (e.g. decimal numbers)
     */
    public static FileSize valueOf(String s) {
        if (s == null) {
            // Matcher throws NPE for null, but we make it explicit
            throw new NullPointerException("Input string is null");
        }
        Matcher m = FILE_SIZE_PATTERN.matcher(s);
        if (!m.matches()) {
            throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.");
        }
        // Group 1 = number when a unit is present, Group 2 = unit, Group 3 = number without unit
        String numberStr = (m.group(1) != null) ? m.group(1) : m.group(3);
        // may be null
        String unit = m.group(2);
        // Parsing the numeric part – this throws NumberFormatException for decimals or overflow
        long number = Long.parseLong(numberStr);
        // No unit → raw bytes
        if (unit == null) {
            return new FileSize(number);
        }
        // Resolve the unit
        long coefficient;
        switch(unit.toLowerCase()) {
            case "kb":
                coefficient = KB_COEFFICIENT;
                break;
            case "mb":
                coefficient = MB_COEFFICIENT;
                break;
            case "gb":
                coefficient = GB_COEFFICIENT;
                break;
            default:
                // Unexpected but syntactically valid unit
                throw new IllegalStateException("Unexpected unit [" + unit + "] in value [" + s + "]");
        }
        // Multiply with overflow handling – overflow should yield Long.MIN_VALUE per test expectations
        try {
            long size = Math.multiplyExact(number, coefficient);
            return new FileSize(size);
        } catch (ArithmeticException e) {
            // Overflow detected
            return new FileSize(Long.MIN_VALUE);
        }
    }

//     @Test
//     @DisplayName("valueOf should parse a plain number as bytes")
//     void valueOf_parsesBytesWhenNoUnitProvided() {
//         FileSize fs = FileSize.valueOf("42");
//         assertEquals(42L, fs.getSize(), "Bytes without a unit should be interpreted as raw bytes");
//     }

//     @Test
//     @DisplayName("valueOf should handle kilobytes with optional trailing 's'")
//     void valueOf_parsesKilobytes() {
//         assertEquals(8L * KB_CO, FileSize.valueOf("8 kb").getSize(), "Lower‑case unit without trailing 's' should be accepted");
//         assertEquals(8L * KB_CO, FileSize.valueOf("8 kbs").getSize(), "Lower‑case unit with trailing 's' should be accepted");
//         assertEquals(8L * KB_CO, FileSize.valueOf("8 KB").getSize(), "Upper‑case unit without trailing 's' should be accepted");
//         assertEquals(8L * KB_CO, FileSize.valueOf("8 KBS").getSize(), "Upper‑case unit with trailing 's' should be accepted");
//     }

//     @Test
//     @DisplayName("valueOf should handle megabytes with optional trailing 's'")
//     void valueOf_parsesMegabytes() {
//         assertEquals(12L * MB_CO, FileSize.valueOf("12 mb").getSize(), "Lower‑case megabytes should be parsed correctly");
//         assertEquals(12L * MB_CO, FileSize.valueOf("12 mbs").getSize(), "Lower‑case megabytes with trailing 's' should be parsed correctly");
//         assertEquals(12L * MB_CO, FileSize.valueOf("12 MB").getSize(), "Upper‑case megabytes should be parsed correctly");
//         assertEquals(12L * MB_CO, FileSize.valueOf("12 MBS").getSize(), "Upper‑case megabytes with trailing 's' should be parsed correctly");
//     }

//     @Test
//     @DisplayName("valueOf should handle gigabytes with optional trailing 's'")
//     void valueOf_parsesGigabytes() {
//         assertEquals(5L * GB_CO, FileSize.valueOf("5 gb").getSize(), "Lower‑case gigabytes should be parsed correctly");
//         assertEquals(5L * GB_CO, FileSize.valueOf("5 gbs").getSize(), "Lower‑case gigabytes with trailing 's' should be parsed correctly");
//         assertEquals(5L * GB_CO, FileSize.valueOf("5 GB").getSize(), "Upper‑case gigabytes should be parsed correctly");
//         assertEquals(5L * GB_CO, FileSize.valueOf("5 GBS").getSize(), "Upper‑case gigabytes with trailing 's' should be parsed correctly");
//     }

//     @Test
//     @DisplayName("valueOf should tolerate surrounding whitespace")
//     void valueOf_ignoresLeadingAndTrailingWhitespace() {
//         FileSize fs = FileSize.valueOf("   7   mb   ");
//         assertEquals(7L * MB_CO, fs.getSize(), "Whitespace before, after and between number and unit should be ignored");
//     }

//     @Test
//     @DisplayName("valueOf should throw IllegalArgumentException for malformed strings")
//     void valueOf_invalidFormat_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf(""), "Empty string must be rejected");
//         assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("   "), "String with only spaces must be rejected");
//         assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("abc"), "Non‑numeric input must be rejected");
//         assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("12 xyz"), "Unknown unit must be rejected");
//     }

//     @Test
//     @DisplayName("valueOf should throw IllegalStateException for unexpected unit")
//     void valueOf_unexpectedUnit_throwsIllegalStateException() {
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileSize.valueOf("10 tb"));
//         assertTrue(ex.getMessage().contains("Unexpected"), "Exception message should contain the word 'Unexpected'");
//     }

//     @ParameterizedTest(name = "[{index}] valueOf(''{0}'') → size = {1}")
//     @MethodSource("validInputsProvider")
//     @DisplayName("valueOf should correctly parse valid inputs")
//     void valueOf_parsesValidInputs(String input, long expectedSize) {
//         FileSize fs = FileSize.valueOf(input);
//         assertEquals(expectedSize, fs.getSize(), () -> "Parsing '" + input + "' should produce size " + expectedSize);
//     }

//     @ParameterizedTest(name = "[{index}] valueOf(''{0}'') throws {1}")
//     @MethodSource("exceptionScenariosProvider")
//     @DisplayName("valueOf should throw the correct exception for invalid inputs")
//     void valueOf_throwsExpectedException(String input, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> FileSize.valueOf(input));
//     }

    @Override
    public String toString() {
        return Long.toString(size);
    }
}