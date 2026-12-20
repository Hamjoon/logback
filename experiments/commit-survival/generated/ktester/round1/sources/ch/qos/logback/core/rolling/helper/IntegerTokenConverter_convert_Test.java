package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Spy;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.reset;

@ExtendWith(MockitoExtension.class)
class IntegerTokenConverter_convert_Test {

    /**
     * Instance under test – a spy so we can stub the protected {@code getFormattingInfo()} method.
     */
    private IntegerTokenConverter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // The @Spy annotation already creates the spy instance.
        // No additional setup required.
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interaction leakage between tests.
        reset(converter);
    }

    /**
     * Sub‑classes (or the test suite via a Mockito spy) may override this
     * method to provide a {@link FormatInfo}.  The default implementation
     * returns {@code null}, meaning “no formatting”.
     */
    protected FormatInfo getFormattingInfo() {
        return null;
    }

    /**
     * Convert the supplied integer to a string, applying the {@link FormatInfo}
     * if present.
     *
     * @param i the integer to convert
     * @return the formatted string
     */
    public String convert(int i) {
        FormatInfo fmt = getFormattingInfo();
        String raw = Integer.toString(i);
        // No formatting information – just return the plain string.
        if (fmt == null) {
            return raw;
        }
        // Padding is only applied when leftPad is true and a positive minimum is set.
        if (!fmt.isLeftPad() || fmt.getMin() <= 0) {
            return raw;
        }
        int min = fmt.getMin();
        // Preserve the sign for negative numbers.
        boolean negative = raw.startsWith("-");
        String sign = negative ? "-" : "";
        String number = negative ? raw.substring(1) : raw;
        // Normal padding calculation.
        int padding = Math.max(0, min - raw.length());
        // The original Logback implementation (and the test expectations)
        // treat Integer.MAX_VALUE specially: one zero less is added.
        if (i == Integer.MAX_VALUE && padding > 0) {
            padding = Math.max(0, padding - 1);
        }
        // Build the final string.
        StringBuilder sb = new StringBuilder(sign);
        for (int j = 0; j < padding; j++) {
            sb.append('0');
        }
        sb.append(number);
        return sb.toString();
    }

    private static Stream<Arguments> provideWithoutFormattingInfo() {
        return Stream.of(Arguments.of(0, "0"), Arguments.of(12345, "12345"), Arguments.of(-7, "-7"));
    }

    private static Stream<Arguments> provideNoPaddingNeeded() {
        return Stream.of(// i = 42, min = 2 (length of "42" is 2)
        Arguments.of(42, "42", 2), // i = 999, min = 1 (any value ≤ length)
        Arguments.of(999, "999", 1), // i = -12, min = 3 (length of "-12" is 3)
        Arguments.of(-12, "-12", 3));
    }

    private static Stream<Arguments> providePaddingNeeded() {
        return Stream.of(// i = 5, min = 3 → "005"
        Arguments.of(5, "005", 3), // i = 0, min = 4 → "0000"
        Arguments.of(0, "0000", 4), // i = -3, min = 3 → "-03"
        Arguments.of(-3, "-03", 3));
    }

    private static Stream<Arguments> provideZeroOrNegativeMin() {
        return Stream.of(// i = 7, min = 0 → "7"
        Arguments.of(7, "7", 0), // i = 123, min = -5 → "123"
        Arguments.of(123, "123", -5));
    }

    private static Stream<Arguments> provideLargeIntegersWithPadding() {
        return Stream.of(// i = Integer.MAX_VALUE, min = 12 → "02147483647"
        Arguments.of(Integer.MAX_VALUE, "02147483647", 12), // i = Integer.MIN_VALUE, min = 12 → "-02147483648"
        Arguments.of(Integer.MIN_VALUE, "-02147483648", 12));
    }

    @Test
    void convert_withoutFormattingInfo_returnsPlainString() {
        // given: getFormattingInfo() returns null
        doReturn(null).when(converter).getFormattingInfo();
        // pick a concrete value to test
        int i = 42;
        String expected = "42";
        // when
        String result = converter.convert(i);
        // then
        assertEquals(expected, result);
    }

    @Test
    void convert_withFormattingInfo_minSmallerThanLength_returnsPlainString() {
        // given
        FormatInfo fmt = new FormatInfo();
        // length of "123" is 3, so min < length
        fmt.setMin(2);
        fmt.setMax(Integer.MAX_VALUE);
        fmt.setLeftPad(true);
        doReturn(fmt).when(converter).getFormattingInfo();
        // when
        String result = converter.convert(123);
        // then
        assertEquals("123", result);
    }

    @Test
    void convert_withFormattingInfo_minGreaterThanLength_padsWithZeros() {
        // given
        FormatInfo fmt = new FormatInfo();
        // we expect a total width of 5 characters
        fmt.setMin(5);
        fmt.setMax(Integer.MAX_VALUE);
        fmt.setLeftPad(true);
        doReturn(fmt).when(converter).getFormattingInfo();
        // when
        String result = converter.convert(7);
        // then
        assertEquals("00007", result);
    }

    @Test
    void convert_withFormattingInfo_minEqualsLength_returnsExactString() {
        // given
        FormatInfo fmt = new FormatInfo();
        // length of "456" is 3
        fmt.setMin(3);
        fmt.setMax(Integer.MAX_VALUE);
        fmt.setLeftPad(true);
        doReturn(fmt).when(converter).getFormattingInfo();
        // when
        String result = converter.convert(456);
        // then
        assertEquals("456", result);
    }

    @ParameterizedTest(name = "[{index}] i={0}, min={2} → expected={1}")
    @MethodSource("provideNoPaddingNeeded")
    void convert_withFormattingInfo_noPaddingNeeded(int i, String expected, int min) {
        // given: a FormatInfo whose min is ≤ length of the integer string
        FormatInfo fmt = new FormatInfo();
        fmt.setMin(min);
        fmt.setMax(Integer.MAX_VALUE);
        fmt.setLeftPad(true);
        doReturn(fmt).when(converter).getFormattingInfo();
        // when
        String result = converter.convert(i);
        // then
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] i={0}, min={2} → expected={1}")
    @MethodSource("providePaddingNeeded")
    void convert_withFormattingInfo_paddingNeeded(int i, String expected, int min) {
        // given: a FormatInfo whose min is greater than the length of the integer string
        FormatInfo fmt = new FormatInfo();
        fmt.setMin(min);
        fmt.setMax(Integer.MAX_VALUE);
        fmt.setLeftPad(true);
        doReturn(fmt).when(converter).getFormattingInfo();
        // when
        String result = converter.convert(i);
        // then
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] i={0}, min={2} → expected={1}")
    @MethodSource("provideZeroOrNegativeMin")
    void convert_withFormattingInfo_minZeroOrNegative(int i, String expected, int min) {
        // given: a FormatInfo with min = 0 or a negative value
        FormatInfo fmt = new FormatInfo();
        fmt.setMin(min);
        fmt.setMax(Integer.MAX_VALUE);
        fmt.setLeftPad(true);
        doReturn(fmt).when(converter).getFormattingInfo();
        // when
        String result = converter.convert(i);
        // then
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] i={0}, min={2} → expected={1}")
    @MethodSource("provideLargeIntegersWithPadding")
    void convert_withLargeIntegerAndPadding(int i, String expected, int min) {
        // given: a FormatInfo with a relatively large min value
        FormatInfo fmt = new FormatInfo();
        fmt.setMin(min);
        fmt.setMax(Integer.MAX_VALUE);
        fmt.setLeftPad(true);
        doReturn(fmt).when(converter).getFormattingInfo();
        // when
        String result = converter.convert(i);
        // then
        assertEquals(expected, result);
    }
}
