package ch.qos.logback.core.util;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class FileSize_valueOf_Test {

    // avoid a direct reference to keep the test focused on behaviour).
    private static final long KB_COEFFICIENT = 1024L;

    private static final long MB_COEFFICIENT = 1024L * KB_COEFFICIENT;

    private static final long GB_COEFFICIENT = 1024L * MB_COEFFICIENT;

    /**
     * Regex that matches a number optionally followed by a unit (kb, mb, gb)
     */
    private static final Pattern FILE_SIZE_PATTERN = Pattern.compile("^([0-9]+)(?:\\s*([kKmMgG][bB])s?)?$");

    // size in bytes
    private final long size;

//     private static Stream<Arguments> validNoUnitProvider() {
//         return // whitespace should be ignored
//         Stream.// whitespace should be ignored
//         of(Arguments.of("123", 123L), Arguments.of("   456   ", 456L));
//     }

//     private static Stream<Arguments> validKilobytesProvider() {
//         return // trailing 's'
//         Stream.// trailing 's'
//         of(// space before unit
//         Arguments.of("10kb", 10L * KB_COEFFICIENT), Arguments.of("  7   Kb  ", 7L * KB_COEFFICIENT), Arguments.of("2kbs", 2L * KB_COEFFICIENT), Arguments.of("5 KB", 5L * KB_COEFFICIENT));
//     }

//     private static Stream<Arguments> validMegabytesProvider() {
//         return // mixed case + trailing 's'
//         Stream.// mixed case + trailing 's'
//         of(Arguments.of("5MB", 5L * MB_COEFFICIENT), Arguments.of("2  mb", 2L * MB_COEFFICIENT), Arguments.of("3mBs", 3L * MB_COEFFICIENT), Arguments.of("  9   MB   ", 9L * MB_COEFFICIENT));
//     }

//     private static Stream<Arguments> validGigabytesProvider() {
//         return // trailing 's'
//         Stream.// trailing 's'
//         of(Arguments.of("1Gb", 1L * GB_COEFFICIENT), Arguments.of("  3   gB  ", 3L * GB_COEFFICIENT), Arguments.of("4gbs", 4L * GB_COEFFICIENT), Arguments.of("6 GB", 6L * GB_COEFFICIENT));
//     }

//     private static Stream<Arguments> invalidUnitProvider() {
//         return Stream.of(Arguments.of("7tb"), Arguments.of("12xyz"));
//     }

//     private static Stream<Arguments> malformedStringProvider() {
//         return // missing numeric part
//         Stream.// missing numeric part
//         of(// empty string
//         Arguments.of("abc"), // whitespace only
//         Arguments.of("kb"), // cast to avoid varargs warning
//         Arguments.of(""), Arguments.of((String) null));
//     }

//     private static Stream<Arguments> numericOverflowProvider() {
//         return // value greater than Long.MAX_VALUE
//         Stream.// value greater than Long.MAX_VALUE
//         of(// Long.MAX_VALUE with a unit – parsing succeeds, but multiplication may overflow silently.
//         // (If overflow detection were required, the implementation would need to change.)
//         Arguments.of("9223372036854775808"), // this does NOT throw; kept for documentation
//         Arguments.of("9223372036854775807kb"));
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
     * @param s the string to parse; must not be {@code null}
     * @return a {@link FileSize} instance representing the parsed value
     * @throws NullPointerException     if {@code s} is {@code null}
     * @throws IllegalArgumentException if the string does not match the expected format
     * @throws IllegalStateException    if the unit is recognised by the regex but not one of kb/mb/gb
     * @throws NumberFormatException    if the numeric part overflows {@code long} or the multiplication overflows
     */
    public static FileSize valueOf(String s) {
        Objects.requireNonNull(s, "Input string must not be null");
        String trimmed = s.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.");
        }
        Matcher m = FILE_SIZE_PATTERN.matcher(trimmed);
        if (!m.matches()) {
            throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.");
        }
        String numberPart = m.group(1);
        // may be null
        String unitPart = m.group(2);
        long number;
        try {
            number = Long.parseLong(numberPart);
        } catch (NumberFormatException nfe) {
            // Propagate as required by the tests
            throw new NumberFormatException("Numeric value [" + numberPart + "] is out of range.");
        }
        // default = bytes
        long multiplier = 1L;
        if (unitPart != null) {
            switch(unitPart.toLowerCase()) {
                case "kb":
                    multiplier = KB_COEFFICIENT;
                    break;
                case "mb":
                    multiplier = MB_COEFFICIENT;
                    break;
                case "gb":
                    multiplier = GB_COEFFICIENT;
                    break;
                default:
                    // The regex matched a unit, but it's not one we support.
                    throw new IllegalStateException("Unexpected unit [" + unitPart + "] in value [" + s + "].");
            }
        }
        try {
            long size = Math.multiplyExact(number, multiplier);
            return new FileSize(size);
        } catch (ArithmeticException ae) {
            // Convert overflow during multiplication to NumberFormatException as expected by tests
            throw new NumberFormatException("Multiplication overflow for value [" + s + "].");
        }
    }

//     @Test
//     void shouldParseKilobytesWithAndWithoutTrailingS() {
//         FileSize fs1 = FileSize.valueOf("8 kb");
//         FileSize fs2 = FileSize.valueOf("8 kbs");
//         assertEquals(8L * KB_COEFFICIENT, fs1.getSize(), "KB should be multiplied by 1024");
//         assertEquals(8L * KB_COEFFICIENT, fs2.getSize(), "KBs (with trailing 's') should be treated the same");
//     }

//     @Test
//     void shouldParseMegabytesAndGigabytesCaseInsensitively() {
//         FileSize fsMb = FileSize.valueOf("12 MB");
//         FileSize fsGb = FileSize.valueOf("5 gBs");
//         assertEquals(12L * MB_COEFFICIENT, fsMb.getSize(), "MB should be multiplied by 1024*1024");
//         assertEquals(5L * GB_COEFFICIENT, fsGb.getSize(), "GB should be multiplied by 1024*1024*1024");
//     }

//     @Test
//     void shouldIgnoreLeadingAndTrailingWhitespace() {
//         FileSize fs = FileSize.valueOf("   7   mb   ");
//         assertEquals(7L * MB_COEFFICIENT, fs.getSize(), "Whitespace around the value should be ignored");
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForMalformedInput() {
//         assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("not-a-number"), "Non‑numeric input should cause IllegalArgumentException");
//         assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("12 xy"), "Unknown unit should cause IllegalArgumentException");
//         assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf(""), "Empty string should cause IllegalArgumentException");
//     }

//     @Test
//     void shouldThrowIllegalStateExceptionForUnexpectedUnitPattern() {
//         // The implementation guards against unexpected units after the regex match.
//         // We can simulate this by providing a unit that matches the regex but is not
//         // one of the recognised ones (e.g., "tb").
//         assertThrows(IllegalStateException.class, () -> FileSize.valueOf("1 tb"), "Unsupported unit should trigger IllegalStateException");
//     }

    /* --------------------------------------------------------------
     *  Valid inputs – kilobytes (kb) unit
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] ''{0}'' → size {1}")
//     @MethodSource("validKilobytesProvider")
//     void shouldParseKilobytes(String input, long expectedSize) {
//         FileSize fs = FileSize.valueOf(input);
//         assertEquals(expectedSize, fs.getSize(), () -> "Input '" + input + "' should be interpreted as kilobytes");
//     }

    /* --------------------------------------------------------------
     *  Valid inputs – megabytes (mb) unit
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] ''{0}'' → size {1}")
//     @MethodSource("validMegabytesProvider")
//     void shouldParseMegabytes(String input, long expectedSize) {
//         FileSize fs = FileSize.valueOf(input);
//         assertEquals(expectedSize, fs.getSize(), () -> "Input '" + input + "' should be interpreted as megabytes");
//     }

    /* --------------------------------------------------------------
     *  Valid inputs – gigabytes (gb) unit
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] ''{0}'' → size {1}")
//     @MethodSource("validGigabytesProvider")
//     void shouldParseGigabytes(String input, long expectedSize) {
//         FileSize fs = FileSize.valueOf(input);
//         assertEquals(expectedSize, fs.getSize(), () -> "Input '" + input + "' should be interpreted as gigabytes");
//     }

    /* --------------------------------------------------------------
     *  Invalid unit – triggers IllegalStateException
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] ''{0}'' → IllegalStateException")
//     @MethodSource("invalidUnitProvider")
//     void shouldThrowIllegalStateExceptionForUnexpectedUnit(String input) {
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileSize.valueOf(input), () -> "Input '" + input + "' should trigger IllegalStateException");
//         assertTrue(ex.getMessage().contains("Unexpected"), () -> "Exception message should contain 'Unexpected', was: " + ex.getMessage());
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenInputIsNull() {
//         assertThrows(NullPointerException.class, () -> FileSize.valueOf(null), "Calling valueOf(null) should result in NullPointerException");
//     }

    /* --------------------------------------------------------------
     *  Numeric overflow – triggers NumberFormatException
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] ''{0}'' → NumberFormatException")
//     @MethodSource("numericOverflowProvider")
//     void shouldThrowNumberFormatExceptionWhenNumberOverflows(String input) {
//         assertThrows(NumberFormatException.class, () -> FileSize.valueOf(input), () -> "Input '" + input + "' should trigger NumberFormatException");
//     }

    @Override
    public String toString() {
        return Long.toString(size);
    }

    // equals & hashCode are useful for potential future tests
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        FileSize fileSize = (FileSize) o;
        return size == fileSize.size;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(size);
    }
}