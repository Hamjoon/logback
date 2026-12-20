package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileSize_toString_Test {

    // defined in {@link FileSize}.
    private static final long KB_CO = 1024L;

    private static final long MB_CO = 1024L * KB_CO;

    private static final long GB_CO = 1024L * MB_CO;

    private static Stream<Arguments> boundaryConditionsProvider() {
        return Stream.of(// Bytes branch
        Arguments.of(0L, "0 Bytes"), Arguments.of(500L, "500 Bytes"), Arguments.of(1023L, "1023 Bytes"), // KB branch
        Arguments.of(1024L, "1 KB"), Arguments.of(2048L, "2 KB"), Arguments.of(1_048_575L, "1023 KB"), // MB branch
        Arguments.of(1_048_576L, "1 MB"), Arguments.of(1_053_576L, "1 MB"), // GB branch
        Arguments.of(1_073_741_823L, "1023 MB"), Arguments.of(1_073_741_824L, "1 GB"), Arguments.of(5_368_709_120L, "5 GB"));
    }

    private static Stream<Arguments> negativeSizeProvider() {
        return Stream.of(Arguments.of(-1L, "-1 Bytes"), Arguments.of(-1024L, "-1 KB"), Arguments.of(-1025L, "-1 KB"), Arguments.of(-1_073_741_824L, "-1 GB"));
    }

    private static Stream<Arguments> justAboveThresholdProvider() {
        return Stream.of(Arguments.of(1_025L, "1 KB"), Arguments.of(1_048_577L, "1 MB"), Arguments.of(1_073_741_825L, "1 GB"));
    }

    private static Stream<Arguments> largeSizeProvider() {
        return Stream.of(// exactly 2 GB
        Arguments.of(2_147_483_648L, "2 GB"), // 5 GB + 500 MB (remainder ignored)
        Arguments.of(5_892_997_120L, "5 GB"), // 1 TB = 1024 GB
        Arguments.of(1_099_511_627_776L, "1024 GB"));
    }

    private static Stream<Arguments> extremeLongValuesProvider() {
        return Stream.of(// Long.MAX_VALUE = 9_223_372_036_854_775_807
        Arguments.of(Long.MAX_VALUE, "8589934591 GB"), // Long.MIN_VALUE = -9_223_372_036_854_775_808
        Arguments.of(Long.MIN_VALUE, "-8589934592 GB"));
    }

    @Test
    @DisplayName("toString() should return bytes when size < 1 KB")
    void whenSizeLessThanOneKB_thenReturnsBytes() {
        // given
        FileSize fs = new FileSize(8L);
        // when
        String result = fs.toString();
        // then
        assertEquals("8 Bytes", result);
    }

    @Test
    @DisplayName("toString() should return KB when size is at least 1 KB but < 1 MB")
    void whenSizeBetweenOneKBAndOneMB_thenReturnsKB() {
        // given: 8 KB + 3 Bytes (the extra bytes are ignored by the implementation)
        FileSize fs = new FileSize(8 * KB_CO + 3L);
        // when
        String result = fs.toString();
        // then
        assertEquals("8 KB", result);
    }

    @Test
    @DisplayName("toString() should return MB when size is at least 1 MB but < 1 GB")
    void whenSizeBetweenOneMBAndOneGB_thenReturnsMB() {
        // given: 8 MB + 3 KB (the extra KB are ignored)
        FileSize fs = new FileSize(8 * MB_CO + 3 * KB_CO);
        // when
        String result = fs.toString();
        // then
        assertEquals("8 MB", result);
    }

    @Test
    @DisplayName("toString() should return GB when size is at least 1 GB")
    void whenSizeAtLeastOneGB_thenReturnsGB() {
        // given: exactly 8 GB
        FileSize fs = new FileSize(8 * GB_CO);
        // when
        String result = fs.toString();
        // then
        assertEquals("8 GB", result);
    }

    /**
     * Boundary conditions for the four branches (Bytes, KB, MB, GB).
     */
    @ParameterizedTest(name = "[{index}] size={0} → {1}")
    @MethodSource("boundaryConditionsProvider")
    @DisplayName("Boundary conditions for toString()")
    void testBoundaryConditions(long size, String expected) {
        FileSize fs = new FileSize(size);
        assertEquals(expected, fs.toString(), () -> "Failed for size=" + size);
    }

    /**
     * Handling of negative sizes – the implementation does not guard against
     * negatives and simply performs integer division, preserving the sign.
     */
    @ParameterizedTest(name = "[{index}] size={0} → {1}")
    @MethodSource("negativeSizeProvider")
    @DisplayName("Negative size handling")
    void testNegativeSizes(long size, String expected) {
        FileSize fs = new FileSize(size);
        assertEquals(expected, fs.toString(), () -> "Failed for negative size=" + size);
    }

    /**
     * Values that are just above the conversion thresholds.
     */
    @ParameterizedTest(name = "[{index}] size={0} → {1}")
    @MethodSource("justAboveThresholdProvider")
    @DisplayName("Just‑above threshold conversions")
    void testJustAboveThresholds(long size, String expected) {
        FileSize fs = new FileSize(size);
        assertEquals(expected, fs.toString(), () -> "Failed for size just above threshold=" + size);
    }

    /**
     * Large values that exceed the GB range (the method only knows about GB).
     */
    @ParameterizedTest(name = "[{index}] size={0} → {1}")
    @MethodSource("largeSizeProvider")
    @DisplayName("Large size conversions beyond GB")
    void testLargeSizesBeyondGB(long size, String expected) {
        FileSize fs = new FileSize(size);
        assertEquals(expected, fs.toString(), () -> "Failed for large size=" + size);
    }

    /**
     * Extreme {@code long} values to ensure no overflow or unexpected behaviour.
     */
    @ParameterizedTest(name = "[{index}] size={0} → {1}")
    @MethodSource("extremeLongValuesProvider")
    @DisplayName("Extreme long values")
    void testExtremeLongValues(long size, String expected) {
        FileSize fs = new FileSize(size);
        assertEquals(expected, fs.toString(), () -> "Failed for extreme long value=" + size);
    }
}
