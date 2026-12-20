package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class IntegerTokenConverter_convert_Test {

    // System under test – a spy so we can stub getFormattingInfo()
    private IntegerTokenConverter converterSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and spy on it
        IntegerTokenConverter realConverter = new IntegerTokenConverter();
        converterSpy = spy(realConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interference between tests
        clearInvocations(converterSpy);
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideMinLessOrEqualLength() {
        return Stream.of(arguments(7, 1, "7"), arguments(42, 1, "42"), arguments(-5, 2, "-5"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideMinGreaterThanLength() {
        return Stream.of(arguments(3, 4, "0003"), arguments(99, 5, "00099"), arguments(-7, 5, "000-7"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideEdgeCasesForMin() {
        return Stream.of(arguments(0, 0, "0"));
    }

    @Test
    void convert_withoutFormattingInfo_returnsPlainString() {
        // GIVEN: getFormattingInfo() returns null
        doReturn(null).when(converterSpy).getFormattingInfo();
        // WHEN
        String resultZero = converterSpy.convert(0);
        String resultNeg = converterSpy.convert(-123);
        // THEN
        assertEquals("0", resultZero, "When FormattingInfo is null, 0 should be returned unchanged");
        assertEquals("-123", resultNeg, "When FormattingInfo is null, negative numbers should keep the sign");
        verify(converterSpy, times(2)).getFormattingInfo();
    }

    @Test
    void convert_withFormattingInfo_minLessThanLength_returnsPlainString() {
        // GIVEN: a FormatInfo whose min is smaller than the number of digits
        FormatInfo fmt = mock(FormatInfo.class);
        // number "123" has length 3 > 1
        when(fmt.getMin()).thenReturn(1);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(123);
        // THEN
        assertEquals("123", result);
        verify(fmt, times(1)).getMin();
    }

    @Test
    void convert_withFormattingInfo_minGreaterThanLength_padsWithZeros() {
        // GIVEN: a FormatInfo whose min is larger than the number of digits
        FormatInfo fmt = mock(FormatInfo.class);
        // we expect 2 leading zeros for "7"
        when(fmt.getMin()).thenReturn(5);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(7);
        // THEN
        assertEquals("00007", result);
        verify(fmt, times(1)).getMin();
    }

    @Test
    void convert_withFormattingInfo_exactLength_returnsUnchangedString() {
        // GIVEN: min equals the length of the integer string
        FormatInfo fmt = mock(FormatInfo.class);
        // "99" length is 2
        when(fmt.getMin()).thenReturn(2);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(99);
        // THEN
        assertEquals("99", result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: FormattingInfo present – min <= length of string
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] i={0}, min={1} → {2}")
    @MethodSource("provideMinLessOrEqualLength")
    void convert_withFormattingInfo_minLessOrEqualLength(int i, int min, String expected) {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(min);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(i);
        // THEN
        assertEquals(expected, result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: FormattingInfo present – min > length of string (zero padding)
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] i={0}, min={1} → {2}")
    @MethodSource("provideMinGreaterThanLength")
    void convert_withFormattingInfo_minGreaterThanLength(int i, int min, String expected) {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(min);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(i);
        // THEN
        assertEquals(expected, result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: Edge cases for min value
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] i={0}, min={1} → {2}")
    @MethodSource("provideEdgeCasesForMin")
    void convert_edgeCasesForMin(int i, int min, String expected) {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(min);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(i);
        // THEN
        assertEquals(expected, result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: Negative number with padding exceeding length
     * --------------------------------------------------------------------- */
    @Test
    void convert_negativeNumber_paddingExceedsLength() {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(8);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(-12345);
        // THEN
        assertEquals("00-12345", result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: Zero with padding
     * --------------------------------------------------------------------- */
    @Test
    void convert_zeroWithPadding() {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(5);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(0);
        // THEN
        assertEquals("00000", result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: Integer.MAX_VALUE without padding
     * --------------------------------------------------------------------- */
    @Test
    void convert_intMax_withoutPadding() {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(10);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(Integer.MAX_VALUE);
        // THEN
        assertEquals("2147483647", result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: Integer.MAX_VALUE with padding
     * --------------------------------------------------------------------- */
    @Test
    void convert_intMax_withPadding() {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(12);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(Integer.MAX_VALUE);
        // THEN
        assertEquals("0012147483647", result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: Integer.MIN_VALUE without padding
     * --------------------------------------------------------------------- */
    @Test
    void convert_intMin_withoutPadding() {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(11);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(Integer.MIN_VALUE);
        // THEN
        assertEquals("-2147483648", result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: Integer.MIN_VALUE with padding
     * --------------------------------------------------------------------- */
    @Test
    void convert_intMin_withPadding() {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(13);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(Integer.MIN_VALUE);
        // THEN
        assertEquals("00-2147483648", result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: Negative min value (no padding)
     * --------------------------------------------------------------------- */
    @Test
    void convert_negativeMinValue_noPadding() {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(-5);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(123);
        // THEN
        assertEquals("123", result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: Positive number with single zero padding (min=2)
     * --------------------------------------------------------------------- */
    @Test
    void convert_positiveSingleZeroPadding() {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(2);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(5);
        // THEN
        assertEquals("05", result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: Negative number with zero before sign (min=3)
     * --------------------------------------------------------------------- */
    @Test
    void convert_negativeNumberZeroBeforeSign() {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenReturn(3);
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN
        String result = converterSpy.convert(-1);
        // THEN
        assertEquals("0-1", result);
        verify(fmt, times(1)).getMin();
    }

    /* --------------------------------------------------------------------- *
     *  Group: FormattingInfo.getMin throws RuntimeException
     * --------------------------------------------------------------------- */
    @Test
    void convert_formattingInfoGetMinThrowsRuntimeException() {
        // GIVEN
        FormatInfo fmt = mock(FormatInfo.class);
        when(fmt.getMin()).thenThrow(new RuntimeException("forced exception"));
        doReturn(fmt).when(converterSpy).getFormattingInfo();
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> converterSpy.convert(0), "Expected convert(int) to propagate RuntimeException from getMin()");
        assertEquals("forced exception", thrown.getMessage());
        verify(fmt, times(1)).getMin();
    }
}
