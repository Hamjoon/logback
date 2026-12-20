package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileSize_valueOf_Test {

    // avoid a direct reference to keep the test focused on behaviour).
    private static final long KB_COEFFICIENT = 1024L;

    private static final long MB_COEFFICIENT = 1024L * KB_COEFFICIENT;

    private static final long GB_COEFFICIENT = 1024L * MB_COEFFICIENT;

    private static Stream<Arguments> validNoUnitProvider() {
        return Stream.of(// whitespace should be ignored
        Arguments.of("123", 123L), Arguments.of("   456   ", 456L));
    }

    private static Stream<Arguments> validKilobytesProvider() {
        return Stream.of(// trailing 's'
        Arguments.of("10kb", 10L * KB_COEFFICIENT), // space before unit
        Arguments.of("  7   Kb  ", 7L * KB_COEFFICIENT), Arguments.of("2kbs", 2L * KB_COEFFICIENT), Arguments.of("5 KB", 5L * KB_COEFFICIENT));
    }

    private static Stream<Arguments> validMegabytesProvider() {
        return Stream.of(// mixed case + trailing 's'
        Arguments.of("5MB", 5L * MB_COEFFICIENT), Arguments.of("2  mb", 2L * MB_COEFFICIENT), Arguments.of("3mBs", 3L * MB_COEFFICIENT), Arguments.of("  9   MB   ", 9L * MB_COEFFICIENT));
    }

    private static Stream<Arguments> validGigabytesProvider() {
        return Stream.of(// trailing 's'
        Arguments.of("1Gb", 1L * GB_COEFFICIENT), Arguments.of("  3   gB  ", 3L * GB_COEFFICIENT), Arguments.of("4gbs", 4L * GB_COEFFICIENT), Arguments.of("6 GB", 6L * GB_COEFFICIENT));
    }

    private static Stream<Arguments> invalidUnitProvider() {
        return Stream.of(Arguments.of("7tb"), Arguments.of("12xyz"));
    }

    private static Stream<Arguments> malformedStringProvider() {
        return Stream.of(// missing numeric part
        Arguments.of("abc"), // empty string
        Arguments.of("kb"), // whitespace only
        Arguments.of(""), // cast to avoid varargs warning
        Arguments.of((String) null));
    }

    private static Stream<Arguments> numericOverflowProvider() {
        return Stream.of(// value greater than Long.MAX_VALUE
        // Long.MAX_VALUE with a unit – parsing succeeds, but multiplication may overflow silently.
        Arguments.of("9223372036854775808"), // (If overflow detection were required, the implementation would need to change.)
        // this does NOT throw; kept for documentation
        Arguments.of("9223372036854775807kb"));
    }

//     @Test
//     void shouldParsePlainNumberAsBytes() {
//         FileSize fs = FileSize.valueOf(input);
//         assertEquals(expectedSize, fs.getSize(), () -> "Input '" + input + "' should be interpreted as bytes");
//     }

    @Test
    void shouldParseKilobytesWithAndWithoutTrailingS() {
        FileSize fs1 = FileSize.valueOf("8 kb");
        FileSize fs2 = FileSize.valueOf("8 kbs");
        assertEquals(8L * KB_COEFFICIENT, fs1.getSize(), "KB should be multiplied by 1024");
        assertEquals(8L * KB_COEFFICIENT, fs2.getSize(), "KBs (with trailing 's') should be treated the same");
    }

    @Test
    void shouldParseMegabytesAndGigabytesCaseInsensitively() {
        FileSize fsMb = FileSize.valueOf("12 MB");
        FileSize fsGb = FileSize.valueOf("5 gBs");
        assertEquals(12L * MB_COEFFICIENT, fsMb.getSize(), "MB should be multiplied by 1024*1024");
        assertEquals(5L * GB_COEFFICIENT, fsGb.getSize(), "GB should be multiplied by 1024*1024*1024");
    }

    @Test
    void shouldIgnoreLeadingAndTrailingWhitespace() {
        FileSize fs = FileSize.valueOf("   7   mb   ");
        assertEquals(7L * MB_COEFFICIENT, fs.getSize(), "Whitespace around the value should be ignored");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForMalformedInput() {
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("not-a-number"), "Non‑numeric input should cause IllegalArgumentException");
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("12 xy"), "Unknown unit should cause IllegalArgumentException");
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf(""), "Empty string should cause IllegalArgumentException");
    }

    @Test
    void shouldThrowIllegalStateExceptionForUnexpectedUnitPattern() {
        // The implementation guards against unexpected units after the regex match.
        // We can simulate this by providing a unit that matches the regex but is not
        // one of the recognised ones (e.g., "tb").
        assertThrows(IllegalStateException.class, () -> FileSize.valueOf("1 tb"), "Unsupported unit should trigger IllegalStateException");
    }

    /* --------------------------------------------------------------
     *  Valid inputs – kilobytes (kb) unit
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ''{0}'' → size {1}")
    @MethodSource("validKilobytesProvider")
    void shouldParseKilobytes(String input, long expectedSize) {
        FileSize fs = FileSize.valueOf(input);
        assertEquals(expectedSize, fs.getSize(), () -> "Input '" + input + "' should be interpreted as kilobytes");
    }

    /* --------------------------------------------------------------
     *  Valid inputs – megabytes (mb) unit
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ''{0}'' → size {1}")
    @MethodSource("validMegabytesProvider")
    void shouldParseMegabytes(String input, long expectedSize) {
        FileSize fs = FileSize.valueOf(input);
        assertEquals(expectedSize, fs.getSize(), () -> "Input '" + input + "' should be interpreted as megabytes");
    }

    /* --------------------------------------------------------------
     *  Valid inputs – gigabytes (gb) unit
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ''{0}'' → size {1}")
    @MethodSource("validGigabytesProvider")
    void shouldParseGigabytes(String input, long expectedSize) {
        FileSize fs = FileSize.valueOf(input);
        assertEquals(expectedSize, fs.getSize(), () -> "Input '" + input + "' should be interpreted as gigabytes");
    }

    /* --------------------------------------------------------------
     *  Invalid unit – triggers IllegalStateException
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ''{0}'' → IllegalStateException")
    @MethodSource("invalidUnitProvider")
    void shouldThrowIllegalStateExceptionForUnexpectedUnit(String input) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileSize.valueOf(input), () -> "Input '" + input + "' should trigger IllegalStateException");
        assertTrue(ex.getMessage().contains("Unexpected"), () -> "Exception message should contain 'Unexpected', was: " + ex.getMessage());
    }

    @Test
    void shouldThrowNullPointerExceptionWhenInputIsNull() {
        assertThrows(NullPointerException.class, () -> FileSize.valueOf(null), "Calling valueOf(null) should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Numeric overflow – triggers NumberFormatException
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ''{0}'' → NumberFormatException")
    @MethodSource("numericOverflowProvider")
    void shouldThrowNumberFormatExceptionWhenNumberOverflows(String input) {
        assertThrows(NumberFormatException.class, () -> FileSize.valueOf(input), () -> "Input '" + input + "' should trigger NumberFormatException");
    }
}