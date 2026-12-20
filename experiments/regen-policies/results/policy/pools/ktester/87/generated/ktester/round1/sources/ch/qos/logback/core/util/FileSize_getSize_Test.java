package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileSize_getSize_Test {

    // Constants mirroring those in FileSize for clarity in assertions
    private static final long KB_CO = FileSize.KB_COEFFICIENT;

    private static final long MB_CO = FileSize.MB_COEFFICIENT;

    private static final long GB_CO = FileSize.GB_COEFFICIENT;

    private static Stream<Arguments> positiveUnitProvider() {
        return Stream.of(Arguments.of("10KB", 10L * KB_CO), Arguments.of("2MB", 2L * MB_CO), Arguments.of("1GB", 1L * GB_CO), Arguments.of("0KB", 0L));
    }

    private static Stream<Arguments> bytesProvider() {
        return Stream.of(Arguments.of("123", 123L), Arguments.of("0", 0L));
    }

    private static Stream<Arguments> negativeProvider() {
        return Stream.of(Arguments.of("-5KB", -5L * KB_CO), Arguments.of("-42", -42L));
    }

    private static Stream<Arguments> extremeValuesProvider() {
        return Stream.of(Arguments.of(Long.MAX_VALUE), Arguments.of(Long.MIN_VALUE), Arguments.of(-1L), Arguments.of(1L), Arguments.of(0L));
    }

    private static Stream<Arguments> largeCompositeProvider() {
        return Stream.of(// 1 MB
        Arguments.of("1024KB", 1024L * KB_CO), // 2 GB
        Arguments.of("2048MB", 2048L * MB_CO), // already covered elsewhere
        Arguments.of("1GB", 1L * GB_CO));
    }

    /* -------------------------------------------------------------
     *  Helper method – creates a FileSize instance via reflection
     * ------------------------------------------------------------- */
    private static FileSize createFileSizeViaReflection(long size) throws Exception {
        Constructor<FileSize> ctor = FileSize.class.getDeclaredConstructor(long.class);
        ctor.setAccessible(true);
        return ctor.newInstance(size);
    }

    @Test
    void getSize_returnsConstructorValue() {
        // GIVEN
        long expected = 12345L;
        FileSize fileSize = new FileSize(expected);
        // WHEN
        long actual = fileSize.getSize();
        // THEN
        assertEquals(expected, actual, "getSize should return the value supplied to the constructor");
    }

    @Test
    void getSize_parsesPlainNumberString() {
        // GIVEN
        String input = "42";
        FileSize fileSize = FileSize.valueOf(input);
        // WHEN
        long actual = fileSize.getSize();
        // THEN
        assertEquals(42L, actual, "Plain numeric strings should be interpreted as bytes");
    }

    @Test
    void getSize_parsesKilobytes() {
        // GIVEN
        String input = "8 kb";
        FileSize fileSize = FileSize.valueOf(input);
        // WHEN
        long actual = fileSize.getSize();
        // THEN
        assertEquals(8L * KB_CO, actual, "Kilobyte strings should be multiplied by KB_COEFFICIENT");
    }

    @Test
    void getSize_parsesKilobytesWithPluralS() {
        // GIVEN
        String input = "8 kbs";
        FileSize fileSize = FileSize.valueOf(input);
        // WHEN
        long actual = fileSize.getSize();
        // THEN
        assertEquals(8L * KB_CO, actual, "Plural form of kilobytes should be handled correctly");
    }

    @Test
    void getSize_parsesMegabytes() {
        // GIVEN
        String input = "12 mb";
        FileSize fileSize = FileSize.valueOf(input);
        // WHEN
        long actual = fileSize.getSize();
        // THEN
        assertEquals(12L * MB_CO, actual, "Megabyte strings should be multiplied by MB_COEFFICIENT");
    }

    @Test
    void getSize_parsesGigabytesWithPluralS() {
        // GIVEN
        String input = "5 GBs";
        FileSize fileSize = FileSize.valueOf(input);
        // WHEN
        long actual = fileSize.getSize();
        // THEN
        assertEquals(5L * GB_CO, actual, "Plural form of gigabytes should be handled correctly");
    }

    @Test
    void getSize_isCaseInsensitive() {
        // GIVEN
        String[] variations = { "1 KB", "1 kb", "1 Kb", "1 kB", "1 kbs", "1 MB", "1 mb", "1 GB", "1 gb" };
        long[] expected = { 1L * KB_CO, 1L * KB_CO, 1L * KB_CO, 1L * KB_CO, 1L * KB_CO, 1L * MB_CO, 1L * MB_CO, 1L * GB_CO, 1L * GB_CO };
        for (int i = 0; i < variations.length; i++) {
            FileSize fs = FileSize.valueOf(variations[i]);
            assertEquals(expected[i], fs.getSize(), "Parsing should be case‑insensitive for input: " + variations[i]);
        }
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for valueOf parsing – positive values with units
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parse \"{0}\" → {1}")
    @MethodSource("positiveUnitProvider")
    void getSize_parsesPositiveUnits(String input, long expected) {
        FileSize fs = FileSize.valueOf(input);
        assertEquals(expected, fs.getSize(), () -> "Parsing positive value with unit failed for input: " + input);
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for valueOf parsing – bytes (no unit)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parse \"{0}\" → {1}")
    @MethodSource("bytesProvider")
    void getSize_parsesBytesWhenNoUnit(String input, long expected) {
        FileSize fs = FileSize.valueOf(input);
        assertEquals(expected, fs.getSize(), () -> "Parsing bytes without unit failed for input: " + input);
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for valueOf parsing – negative values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parse \"{0}\" → {1}")
    @MethodSource("negativeProvider")
    void getSize_parsesNegativeValues(String input, long expected) {
        FileSize fs = FileSize.valueOf(input);
        assertEquals(expected, fs.getSize(), () -> "Parsing negative value failed for input: " + input);
    }

    /* -------------------------------------------------------------
     *  Tests for invalid formats – expecting exceptions
     * ------------------------------------------------------------- */
    @Test
    void getSize_unsupportedUnit_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf("10XB"), "Unsupported unit should cause IllegalArgumentException");
    }

    @Test
    void getSize_emptyString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> FileSize.valueOf(""), "Empty string should cause IllegalArgumentException");
    }

    @Test
    void getSize_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> FileSize.valueOf(null), "Null argument should cause NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Reflection based construction – verify getSize returns stored value
     * ------------------------------------------------------------- */
    @Test
    void getSize_reflectionCreatesInstance_returnsExactSize() throws Exception {
        long expected = 5555L;
        FileSize fs = createFileSizeViaReflection(expected);
        assertEquals(expected, fs.getSize(), "Reflection‑created instance should return the exact stored size");
    }

    /* -------------------------------------------------------------
     *  Reflection based construction – extreme long values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] reflect size {0}")
    @MethodSource("extremeValuesProvider")
    void getSize_reflectionExtremeValues(long expected) throws Exception {
        FileSize fs = createFileSizeViaReflection(expected);
        assertEquals(expected, fs.getSize(), "Reflection‑created instance should correctly handle extreme value: " + expected);
    }

    /* -------------------------------------------------------------
     *  Large composite values parsed via valueOf
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parse \"{0}\" → {1}")
    @MethodSource("largeCompositeProvider")
    void getSize_parsesLargeCompositeValues(String input, long expected) {
        FileSize fs = FileSize.valueOf(input);
        assertEquals(expected, fs.getSize(), () -> "Parsing large composite value failed for input: " + input);
    }
}