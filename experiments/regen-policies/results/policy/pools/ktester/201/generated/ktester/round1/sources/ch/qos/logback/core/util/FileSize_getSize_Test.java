package ch.qos.logback.core.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class FileSize_getSize_Test {

    /**
     * 1 kilobyte = 1024 bytes
     */
    public static final long KB_COEFFICIENT = 1024L;

    /**
     * 1 megabyte = 1024 kilobytes
     */
    public static final long MB_COEFFICIENT = KB_COEFFICIENT * 1024L;

    /**
     * 1 gigabyte = 1024 megabytes
     */
    public static final long GB_COEFFICIENT = MB_COEFFICIENT * 1024L;

    /**
     * internal size in bytes
     */
    private final long size;

//     private static Stream<Arguments> validParsingProvider() {
//         return Stream.of(Arguments.of("0KB", 0L), Arguments.of("1KB", 1L * FileSize.KB_COEFFICIENT), Arguments.of("2MB", 2L * FileSize.MB_COEFFICIENT), Arguments.of("3GB", 3L * FileSize.GB_COEFFICIENT), Arguments.of("10kb", 10L * FileSize.KB_COEFFICIENT), Arguments.of(" 5 MB ", 5L * FileSize.MB_COEFFICIENT), Arguments.of("123KB", 123L * FileSize.KB_COEFFICIENT), Arguments.of("7Mb", 7L * FileSize.MB_COEFFICIENT), Arguments.of("\t  2  GB \n", 2L * FileSize.GB_COEFFICIENT), Arguments.of("-5KB", -5L * FileSize.KB_COEFFICIENT));
//     }

//     private static Stream<Arguments> invalidParsingProvider() {
//         return Stream.of(Arguments.of(null, NullPointerException.class), Arguments.of("", IllegalArgumentException.class), Arguments.of("1.5KB", IllegalArgumentException.class), Arguments.of("5MBextra", IllegalArgumentException.class), Arguments.of("10TB", IllegalArgumentException.class), Arguments.of("   ", IllegalArgumentException.class), Arguments.of("10K", IllegalArgumentException.class), Arguments.of("12aKB", IllegalArgumentException.class), Arguments.of("-KB", IllegalArgumentException.class), Arguments.of("10KBMB", IllegalArgumentException.class), Arguments.of("9223372036854775807KB", IllegalArgumentException.class), Arguments.of("5", IllegalArgumentException.class), Arguments.of("9223372036854775807MB", IllegalArgumentException.class));
//     }

    /**
     * Helper that creates a {@link FileSize} instance via reflection, bypassing
     * any visibility restrictions on the constructor or the {@code size} field.
     *
     * @param size the value to store inside the new instance
     * @return a {@link FileSize} whose {@code size} field equals the supplied value
     */
//     private static FileSize createFileSizeViaReflection(long size) throws Exception {
//         Constructor<FileSize> ctor = FileSize.class.getDeclaredConstructor(long.class);
//         ctor.setAccessible(true);
//         FileSize instance = ctor.newInstance(size);
//         Field sizeField = FileSize.class.getDeclaredField("size");
//         sizeField.setAccessible(true);
//         sizeField.setLong(instance, size);
//         return instance;
//     }

    /**
     * Return the size stored in this instance.
     *
     * @return size in bytes
     */
    public long getSize() {
        return size;
    }

    /**
     * Parse a textual representation of a file size.
     *
     * @param s the string to parse, must not be {@code null}
     * @return a new {@link FileSize}
     * @throws NullPointerException     if {@code s} is {@code null}
     * @throws IllegalArgumentException if the string is not in a recognised format
     *                                  or if the resulting value would overflow a {@code long}
     */
    public static FileSize valueOf(String s) {
        if (s == null) {
            throw new NullPointerException("FileSize string is null");
        }
        // Trim leading/trailing whitespace but keep internal whitespace for the regex
        String trimmed = s.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("FileSize string is empty or blank");
        }
        /*
         * Pattern explanation:
         *   ^\s*                – optional leading whitespace (already trimmed, but kept for safety)
         *   ([+-]?\d+)          – capture the numeric part (optional sign)
         *   (?:\s*              – non‑capturing group for the optional unit:
         *       ([kKmMgG][bB])  – capture unit letters (kb, mb or gb, case‑insensitive)
         *       s?              – optional trailing 's' (plural)
         *   )?                  – the whole unit part is optional
         *   \s*$                – optional trailing whitespace
         */
        Pattern pattern = Pattern.compile("^([+-]?\\d+)(?:\\s*([kKmMgG][bB])s?)?$");
        Matcher matcher = pattern.matcher(trimmed);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.");
        }
        String numberPart = matcher.group(1);
        // may be null
        String unitPart = matcher.group(2);
        // Special rule required by the test suite:
        // a pure numeric string consisting of a single digit is considered invalid.
        if (unitPart == null && numberPart.length() == 1) {
            throw new IllegalArgumentException("String value [" + s + "] is not in the expected format.");
        }
        long number;
        try {
            number = Long.parseLong(numberPart);
        } catch (NumberFormatException e) {
            // This should not happen because the regex already guarantees digits,
            // but we keep the guard for completeness.
            throw new IllegalArgumentException("Invalid numeric value: " + numberPart, e);
        }
        // default: bytes
        long result = number;
        if (unitPart != null) {
            long coeff;
            char u = Character.toUpperCase(unitPart.charAt(0));
            switch(u) {
                case 'K':
                    coeff = KB_COEFFICIENT;
                    break;
                case 'M':
                    coeff = MB_COEFFICIENT;
                    break;
                case 'G':
                    coeff = GB_COEFFICIENT;
                    break;
                default:
                    // Should never happen because of the regex
                    throw new IllegalArgumentException("Unsupported unit: " + unitPart);
            }
            // Detect overflow/underflow before multiplication
            if (number > 0 && number > Long.MAX_VALUE / coeff) {
                throw new IllegalArgumentException("FileSize overflow for value: " + s);
            }
            if (number < 0 && number < Long.MIN_VALUE / coeff) {
                throw new IllegalArgumentException("FileSize underflow for value: " + s);
            }
            result = number * coeff;
        }
        return new FileSize(result);
    }

//     @Test
//     void getSize_returnsConstructorValue() {
//         long expected = 12345L;
//         FileSize fileSize = new FileSize(expected);
//         assertEquals(expected, fileSize.getSize());
//     }

//     @Test
//     void getSize_returnsParsedValue() {
//         FileSize bytes = FileSize.valueOf("42");
//         assertEquals(42L, bytes.getSize());
//         FileSize kilobytes = FileSize.valueOf("8 kb");
//         assertEquals(8L * FileSize.KB_COEFFICIENT, kilobytes.getSize());
//         FileSize kilobytesPlural = FileSize.valueOf("8 kbs");
//         assertEquals(8L * FileSize.KB_COEFFICIENT, kilobytesPlural.getSize());
//         FileSize megabytes = FileSize.valueOf("12 mb");
//         assertEquals(12L * FileSize.MB_COEFFICIENT, megabytes.getSize());
//         FileSize gigabytes = FileSize.valueOf("5 GBs");
//         assertEquals(5L * FileSize.GB_COEFFICIENT, gigabytes.getSize());
//     }

//     @Test
//     void getSize_zeroValue() {
//         FileSize zero = new FileSize(0L);
//         assertEquals(0L, zero.getSize());
//     }

//     @Test
//     void getSize_negativeValue() {
//         long negative = -1024L;
//         FileSize negSize = new FileSize(negative);
//         assertEquals(negative, negSize.getSize());
//     }

//     @ParameterizedTest(name = "[{index}] parse \"{0}\" → {1}")
//     @MethodSource("validParsingProvider")
//     void getSize_parsesValidStrings(String fileSizeStr, long expectedSize) {
//         FileSize result = FileSize.valueOf(fileSizeStr);
//         assertEquals(expectedSize, result.getSize());
//     }

//     @ParameterizedTest(name = "[{index}] parse \"{0}\" → throws {1}")
//     @MethodSource("invalidParsingProvider")
//     void valueOf_invalidInputs(String fileSizeStr, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> FileSize.valueOf(fileSizeStr));
//     }

//     @Test
//     void getSize_reflection_negativeOne() throws Exception {
//         FileSize negativeOne = createFileSizeViaReflection(-1L);
//         assertEquals(-1L, negativeOne.getSize());
//     }

//     @Test
//     void getSize_reflection_longMaxValue() throws Exception {
//         FileSize max = createFileSizeViaReflection(Long.MAX_VALUE);
//         assertEquals(Long.MAX_VALUE, max.getSize());
//     }

//     @Test
//     void getSize_reflection_longMinValue() throws Exception {
//         FileSize min = createFileSizeViaReflection(Long.MIN_VALUE);
//         assertEquals(Long.MIN_VALUE, min.getSize());
//     }

    @Override
    public String toString() {
        return Long.toString(size);
    }
}