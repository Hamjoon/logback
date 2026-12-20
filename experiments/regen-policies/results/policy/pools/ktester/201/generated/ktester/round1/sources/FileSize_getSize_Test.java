package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileSize_getSize_Test {

    private static Stream<Arguments> validParsingProvider() {
        return Stream.of(// from the first group
        Arguments.of("0KB", 0L), Arguments.of("1KB", 1L * FileSize.KB_COEFFICIENT), Arguments.of("2MB", 2L * FileSize.MB_COEFFICIENT), Arguments.of("3GB", 3L * FileSize.GB_COEFFICIENT), Arguments.of("10kb", 10L * FileSize.KB_COEFFICIENT), Arguments.of(" 5 MB ", 5L * FileSize.MB_COEFFICIENT), // additional cases
        Arguments.of("123KB", 123L * FileSize.KB_COEFFICIENT), Arguments.of("7Mb", 7L * FileSize.MB_COEFFICIENT), Arguments.of("\t  2  GB \n", 2L * FileSize.GB_COEFFICIENT), Arguments.of("-5KB", -5L * FileSize.KB_COEFFICIENT));
    }

    private static Stream<Arguments> invalidParsingProvider() {
        return Stream.of(// null input
        Arguments.of(null, NullPointerException.class), // empty string
        Arguments.of("", IllegalArgumentException.class), // decimal number not supported
        Arguments.of("1.5KB", IllegalArgumentException.class), // trailing characters after a valid unit
        Arguments.of("5MBextra", IllegalArgumentException.class), // overflow when multiplied by coefficient
        Arguments.of("9223372036854775807KB", IllegalArgumentException.class), // unsupported unit
        Arguments.of("10TB", IllegalArgumentException.class), // whitespace only
        Arguments.of("   ", IllegalArgumentException.class), // missing trailing 'B'
        Arguments.of("10K", IllegalArgumentException.class), // non‑numeric characters inside the numeric part
        Arguments.of("12aKB", IllegalArgumentException.class), // sign without numeric part
        Arguments.of("-KB", IllegalArgumentException.class), // multiple unit designators concatenated
        Arguments.of("10KBMB", IllegalArgumentException.class), // overflow with MB coefficient
        Arguments.of("9223372036854775807MB", IllegalArgumentException.class), // missing unit part
        Arguments.of("5", IllegalArgumentException.class));
    }

    /**
     * Helper that creates a {@link FileSize} instance via reflection, bypassing
     * any visibility restrictions on the constructor or the {@code size} field.
     *
     * @param size the value to store inside the new instance
     * @return a {@link FileSize} whose {@code size} field equals the supplied value
     */
    private static FileSize createFileSizeViaReflection(long size) throws Exception {
        // Obtain the (possibly non‑public) constructor that takes a long.
        Constructor<FileSize> ctor = FileSize.class.getDeclaredConstructor(long.class);
        ctor.setAccessible(true);
        FileSize instance = ctor.newInstance(size);
        // Verify (and if necessary, force) that the internal final field holds the value.
        Field sizeField = FileSize.class.getDeclaredField("size");
        sizeField.setAccessible(true);
        // For final fields the reflective write works on most JVMs; we set it again
        // to guarantee the test's intent.
        sizeField.setLong(instance, size);
        return instance;
    }

    /**
     * Verify that the {@code getSize()} method returns the value supplied to the
     * {@link FileSize} constructor.
     */
    @Test
    void getSize_returnsConstructorValue() {
        // given
        long expected = 12345L;
        FileSize fileSize = new FileSize(expected);
        // when
        long actual = fileSize.getSize();
        // then
        assertEquals(expected, actual, "getSize() should return the size passed to the constructor");
    }

    /**
     * Verify that {@code getSize()} returns the correct size after parsing a
     * string with {@link FileSize#valueOf(String)} for various units.
     */
    @Test
    void getSize_returnsParsedValue() {
        // bytes (no unit)
        FileSize bytes = FileSize.valueOf("42");
        assertEquals(42L, bytes.getSize(), "Bytes without unit should be parsed as raw size");
        // kilobytes
        FileSize kilobytes = FileSize.valueOf("8 kb");
        assertEquals(8L * FileSize.KB_COEFFICIENT, kilobytes.getSize(), "KB should be multiplied by KB_COEFFICIENT");
        // kilobytes with plural 's'
        FileSize kilobytesPlural = FileSize.valueOf("8 kbs");
        assertEquals(8L * FileSize.KB_COEFFICIENT, kilobytesPlural.getSize(), "KBS (plural) should be treated the same as KB");
        // megabytes
        FileSize megabytes = FileSize.valueOf("12 mb");
        assertEquals(12L * FileSize.MB_COEFFICIENT, megabytes.getSize(), "MB should be multiplied by MB_COEFFICIENT");
        // gigabytes with plural 's' and mixed case
        FileSize gigabytes = FileSize.valueOf("5 GBs");
        assertEquals(5L * FileSize.GB_COEFFICIENT, gigabytes.getSize(), "GBs (plural, mixed case) should be multiplied by GB_COEFFICIENT");
    }

    /**
     * Edge case: zero size should be handled correctly.
     */
    @Test
    void getSize_zeroValue() {
        FileSize zero = new FileSize(0L);
        assertEquals(0L, zero.getSize(), "Zero size should be returned unchanged");
    }

    /**
     * Edge case: negative size (if allowed) should be returned unchanged.
     * The current implementation does not guard against negatives, so the test
     * documents the existing behaviour.
     */
    @Test
    void getSize_negativeValue() {
        long negative = -1024L;
        FileSize negSize = new FileSize(negative);
        assertEquals(negative, negSize.getSize(), "Negative size should be returned unchanged (no validation in getSize)");
    }

    /**
     * Parameterised test that verifies {@link FileSize#valueOf(String)} correctly
     * parses a wide range of valid inputs and that {@link FileSize#getSize()}
     * returns the expected byte count.
     *
     * The data set mirrors the JSON test cases under the groups
     * "FileSize.getSize()" and "FileSize.getSize() - additional cases".
     */
    @ParameterizedTest(name = "[{index}] parse \"{0}\" → {1}")
    @MethodSource("validParsingProvider")
    void getSize_parsesValidStrings(String fileSizeStr, long expectedSize) {
        // when
        FileSize result = FileSize.valueOf(fileSizeStr);
        // then
        assertEquals(expectedSize, result.getSize(), () -> "Parsing \"" + fileSizeStr + "\" should yield size " + expectedSize);
    }

    /**
     * Parameterised test that verifies {@link FileSize#valueOf(String)} throws
     * the expected exception type for invalid inputs.
     *
     * The data set mirrors the JSON test cases under the groups
     * "FileSize.getSize() - additional cases" (exception part) and
     * "FileSize.valueOf() - additional exception cases".
     */
    @ParameterizedTest(name = "[{index}] parse \"{0}\" → throws {1}")
    @MethodSource("invalidParsingProvider")
    void valueOf_invalidInputs(String fileSizeStr, Class<? extends Throwable> expectedException) {
        // then
        assertThrows(expectedException, () -> FileSize.valueOf(fileSizeStr), () -> "Parsing \"" + fileSizeStr + "\" should throw " + expectedException.getSimpleName());
    }

    /**
     * Using reflection to create a {@link FileSize} instance with a negative
     * internal size verifies that {@link FileSize#getSize()} simply returns the
     * stored value, even when it is negative.
     */
    @Test
    void getSize_reflection_negativeOne() throws Exception {
        FileSize negativeOne = createFileSizeViaReflection(-1L);
        assertEquals(-1L, negativeOne.getSize(), "Reflection‑created instance with size -1 should return -1");
    }

    /**
     * Using reflection to instantiate a {@link FileSize} with {@code Long.MAX_VALUE}
     * verifies that {@link FileSize#getSize()} returns the exact stored value.
     */
    @Test
    void getSize_reflection_longMaxValue() throws Exception {
        FileSize max = createFileSizeViaReflection(Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, max.getSize(), "Reflection‑created instance with Long.MAX_VALUE should return Long.MAX_VALUE");
    }

    /**
     * Using reflection to instantiate a {@link FileSize} with {@code Long.MIN_VALUE}
     * verifies that {@link FileSize#getSize()} returns the exact stored (negative) value.
     */
    @Test
    void getSize_reflection_longMinValue() throws Exception {
        FileSize min = createFileSizeViaReflection(Long.MIN_VALUE);
        assertEquals(Long.MIN_VALUE, min.getSize(), "Reflection‑created instance with Long.MIN_VALUE should return Long.MIN_VALUE");
    }
}
