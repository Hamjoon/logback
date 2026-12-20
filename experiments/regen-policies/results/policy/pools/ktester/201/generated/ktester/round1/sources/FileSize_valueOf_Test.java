package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileSize_valueOf_Test {

    // 1024
    private static final long KB_CO = FileSize.KB_COEFFICIENT;

    // 1024 * 1024
    private static final long MB_CO = FileSize.MB_COEFFICIENT;

    // 1024 * 1024 * 1024
    private static final long GB_CO = FileSize.GB_COEFFICIENT;

    /**
     * Provider for all valid input scenarios.
     */
    private static Stream<Arguments> validInputsProvider() {
        return Stream.of(// Simple numeric value without unit → bytes
        Arguments.of("10", 10L), // Kilobytes (lower‑case, upper‑case, mixed)
        Arguments.of("10kb", 10L * KB_CO), Arguments.of("10KB", 10L * KB_CO), Arguments.of("10Kb", 10L * KB_CO), // Whitespace between number and unit
        Arguments.of("10   kb", 10L * KB_CO), // Megabytes with space before unit
        Arguments.of("10 mb", 10L * MB_CO), // Gigabytes upper‑case
        Arguments.of("1GB", 1L * GB_CO), // Zero with unit
        Arguments.of("0gb", 0L), // Large numeric value without unit
        Arguments.of("1234567890", 1_234_567_890L), // Maximum long value without unit
        Arguments.of("9223372036854775807", Long.MAX_VALUE), // Overflow case: multiplication wraps around (Long.MIN_VALUE)
        Arguments.of("9223372036854775807kb", Long.MIN_VALUE));
    }

    /**
     * Provider for all exception‑raising scenarios.
     */
    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(// Null input → NullPointerException (Pattern.matcher(null))
        Arguments.of(null, NullPointerException.class), // Empty string → IllegalArgumentException
        Arguments.of("", IllegalArgumentException.class), // Only whitespace → IllegalArgumentException
        Arguments.of("   ", IllegalArgumentException.class), // Unsupported unit that matches the regex → IllegalStateException
        Arguments.of("10tb", IllegalStateException.class), // Non‑numeric string → IllegalArgumentException
        Arguments.of("abc", IllegalArgumentException.class), // Number exceeding Long.MAX_VALUE → NumberFormatException from Long.valueOf
        Arguments.of("9223372036854775808", NumberFormatException.class), // Decimal number (matches pattern if LENGTH_PART allows it) → NumberFormatException
        Arguments.of("10.5kb", NumberFormatException.class));
    }

    @Test
    @DisplayName("valueOf should parse a plain number as bytes")
    void valueOf_parsesBytesWhenNoUnitProvided() {
        FileSize fs = FileSize.valueOf("42");
        assertEquals(42L, fs.getSize(), "Bytes without a unit should be interpreted as raw bytes");
    }

    @Test
    @DisplayName("valueOf should handle kilobytes with optional trailing 's'")
    void valueOf_parsesKilobytes() {
        assertEquals(8L * KB_CO, FileSize.valueOf("8 kb").getSize(), "Lower‑case unit without trailing 's' should be accepted");
        assertEquals(8L * KB_CO, FileSize.valueOf("8 kbs").getSize(), "Lower‑case unit with trailing 's' should be accepted");
        assertEquals(8L * KB_CO, FileSize.valueOf("8 KB").getSize(), "Upper‑case unit without trailing 's' should be accepted");
        assertEquals(8L * KB_CO, FileSize.valueOf("8 KBS").getSize(), "Upper‑case unit with trailing 's' should be accepted");
    }

    @Test
    @DisplayName("valueOf should handle megabytes with optional trailing 's'")
    void valueOf_parsesMegabytes() {
        assertEquals(12L * MB_CO, FileSize.valueOf("12 mb").getSize(), "Lower‑case megabytes should be parsed correctly");
        assertEquals(12L * MB_CO, FileSize.valueOf("12 mbs").getSize(), "Lower‑case megabytes with trailing 's' should be parsed correctly");
        assertEquals(12L * MB_CO, FileSize.valueOf("12 MB").getSize(), "Upper‑case megabytes should be parsed correctly");
        assertEquals(12L * MB_CO, FileSize.valueOf("12 MBS").getSize(), "Upper‑case megabytes with trailing 's' should be parsed correctly");
    }

    @Test
    @DisplayName("valueOf should handle gigabytes with optional trailing 's'")
    void valueOf_parsesGigabytes() {
        assertEquals(5L * GB_CO, FileSize.valueOf("5 gb").getSize(), "Lower‑case gigabytes should be parsed correctly");
        assertEquals(5L * GB_CO, FileSize.valueOf("5 gbs").getSize(), "Lower‑case gigabytes with trailing 's' should be parsed correctly");
        assertEquals(5L * GB_CO, FileSize.valueOf("5 GB").getSize(), "Upper‑case gigabytes should be parsed correctly");
        assertEquals(5L * GB_CO, FileSize.valueOf("5 GBS").getSize(), "Upper‑case gigabytes with trailing 's' should be parsed correctly");
    }

    @Test
    @DisplayName("valueOf should tolerate surrounding whitespace")
    void valueOf_ignoresLeadingAndTrailingWhitespace() {
        FileSize fs = FileSize.valueOf("   7   mb   ");
        assertEquals(7L * MB_CO, fs.getSize(), "Whitespace before, after and between number and unit should be ignored");
    }

    @Test
    @DisplayName("valueOf should throw IllegalArgumentException for malformed strings")
    void valueOf_invalidFormat_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf(""), "Empty string must be rejected");
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("   "), "String with only spaces must be rejected");
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("abc"), "Non‑numeric input must be rejected");
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("12 xyz"), "Unknown unit must be rejected");
    }

    @Test
    @DisplayName("valueOf should throw IllegalStateException for unexpected unit")
    void valueOf_unexpectedUnit_throwsIllegalStateException() {
        // The implementation treats any unit other than "", "kb", "mb", "gb" as unexpected.
        // The test verifies that the exception type and message are as defined.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileSize.valueOf("10 tb"));
        assertTrue(ex.getMessage().contains("Unexpected"), "Exception message should contain the word 'Unexpected'");
    }

    @ParameterizedTest(name = "[{index}] valueOf(''{0}'') → size = {1}")
    @MethodSource("validInputsProvider")
    @DisplayName("valueOf should correctly parse valid inputs")
    void valueOf_parsesValidInputs(String input, long expectedSize) {
        FileSize fs = FileSize.valueOf(input);
        assertEquals(expectedSize, fs.getSize(), () -> "Parsing '" + input + "' should produce size " + expectedSize);
    }

    @ParameterizedTest(name = "[{index}] valueOf(''{0}'') throws {1}")
    @MethodSource("exceptionScenariosProvider")
    @DisplayName("valueOf should throw the correct exception for invalid inputs")
    void valueOf_throwsExpectedException(String input, Class<? extends Throwable> expectedException) {
        // Using a lambda to defer the call – null input must be passed directly to valueOf
        assertThrows(expectedException, () -> FileSize.valueOf(input));
    }
}
