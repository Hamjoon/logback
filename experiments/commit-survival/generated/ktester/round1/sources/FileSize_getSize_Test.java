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
class FileSize_getSize_Test {

    /**
     * Coefficients used for calculations – kept in sync with {@link FileSize}.
     */
    private static final long KB_CO = FileSize.KB_COEFFICIENT;

    private static final long MB_CO = FileSize.MB_COEFFICIENT;

    private static final long GB_CO = FileSize.GB_COEFFICIENT;

    /**
     * Arguments for the "basic functionality" group.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// plain numeric strings
        Arguments.of("0", 0L), Arguments.of("123", 123L), // unit specifications (uppercase, no space)
        Arguments.of("1KB", 1L * KB_CO), Arguments.of("2MB", 2L * MB_CO), Arguments.of("3GB", 3L * GB_CO), // negative values
        Arguments.of("-5KB", -5L * KB_CO), // explicit plus sign
        Arguments.of("+3KB", 3L * KB_CO), // maximum long value – should be returned unchanged
        Arguments.of("9223372036854775807", Long.MAX_VALUE));
    }

    /**
     * Arguments for the "whitespace and case handling" group.
     */
    private static Stream<Arguments> whitespaceAndCaseProvider() {
        return Stream.of(// leading / trailing spaces
        Arguments.of("  10KB  ", 10L * KB_CO), // lower‑case unit
        Arguments.of("5kb", 5L * KB_CO), // mixed case
        Arguments.of("7Mb", 7L * MB_CO), // space between number and unit
        Arguments.of("4 GB", 4L * GB_CO), // zero with a unit
        Arguments.of("0MB", 0L), // negative lower‑case unit
        Arguments.of("-2mb", -2L * MB_CO), // explicit plus sign with lower‑case unit
        Arguments.of("+3KB", 3L * KB_CO));
    }

    @Test
    void getSize_returnsConstructorValue() {
        // given
        long expected = 12345L;
        FileSize fileSize = new FileSize(expected);
        // when
        long actual = fileSize.getSize();
        // then
        assertEquals(expected, actual, "getSize() should return the value supplied to the constructor");
    }

    @Test
    void getSize_returnsValueFromValueOf_withoutUnit() {
        // given
        String input = "42";
        long expected = 42L;
        // when
        FileSize fileSize = FileSize.valueOf(input);
        long actual = fileSize.getSize();
        // then
        assertEquals(expected, actual, "valueOf without unit should treat the number as bytes");
    }

    @Test
    void getSize_returnsValueFromValueOf_withKilobytes() {
        // given
        String input = "7 kb";
        long expected = 7L * KB_CO;
        // when
        FileSize fileSize = FileSize.valueOf(input);
        long actual = fileSize.getSize();
        // then
        assertEquals(expected, actual, "valueOf with 'kb' should multiply by KB coefficient");
    }

    @Test
    void getSize_returnsValueFromValueOf_withMegabytes() {
        // given
        String input = "3 MBs";
        long expected = 3L * MB_CO;
        // when
        FileSize fileSize = FileSize.valueOf(input);
        long actual = fileSize.getSize();
        // then
        assertEquals(expected, actual, "valueOf with 'MBs' should multiply by MB coefficient");
    }

    @Test
    void getSize_returnsValueFromValueOf_withGigabytes() {
        // given
        String input = "2 gb";
        long expected = 2L * GB_CO;
        // when
        FileSize fileSize = FileSize.valueOf(input);
        long actual = fileSize.getSize();
        // then
        assertEquals(expected, actual, "valueOf with 'gb' should multiply by GB coefficient");
    }

    @Test
    void getSize_handlesZeroAndLargeValues() {
        // Zero size via constructor
        FileSize zeroSize = new FileSize(0L);
        assertEquals(0L, zeroSize.getSize(), "Zero size should be returned unchanged");
        // Very large size (close to Long.MAX_VALUE but still safe for multiplication)
        long large = Long.MAX_VALUE / 2;
        FileSize largeSize = new FileSize(large);
        assertEquals(large, largeSize.getSize(), "Large size should be returned unchanged");
    }

    /**
     * Basic functionality tests covering plain numbers, units, sign handling
     * and extreme values.
     */
    @ParameterizedTest(name = "[{index}] valueOf({0}) ⇒ {1}")
    @MethodSource("basicFunctionalityProvider")
    void getSize_basicFunctionality(String fileSizeStr, long expected) {
        // when
        FileSize fileSize = FileSize.valueOf(fileSizeStr);
        long actual = fileSize.getSize();
        // then
        assertEquals(expected, actual, () -> String.format("Parsing \"%s\" should yield %d bytes", fileSizeStr, expected));
    }

    /**
     * Whitespace and case handling tests – verifies that the parser is tolerant
     * to surrounding spaces, mixed case units and spaces between the numeric
     * part and the unit.
     */
    @ParameterizedTest(name = "[{index}] valueOf({0}) ⇒ {1}")
    @MethodSource("whitespaceAndCaseProvider")
    void getSize_whitespaceAndCaseHandling(String fileSizeStr, long expected) {
        // when
        FileSize fileSize = FileSize.valueOf(fileSizeStr);
        long actual = fileSize.getSize();
        // then
        assertEquals(expected, actual, () -> String.format("Parsing \"%s\" should yield %d bytes", fileSizeStr, expected));
    }
}
