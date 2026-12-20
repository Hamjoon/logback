package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class IntegerTokenConverter_convert_Test {

    private IntegerTokenConverter converter;

    @Mock
    private FormatInfo formatInfoMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance but spy it so we can stub getFormattingInfo()
        converter = Mockito.spy(new IntegerTokenConverter());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid side‑effects between tests
        Mockito.reset(converter);
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for various min values
     * ------------------------------------------------------------- */
    private static Stream<org.junit.jupiter.params.provider.Arguments> formattingInfoProvider() {
        return Stream.of(// min < length (positive)
        arguments(1234, 2, "1234", "min smaller than length, no padding"), // min == length (positive)
        arguments(56, 2, "56", "min equals length, no padding"), // min > length (positive)
        arguments(9, 4, "0009", "min larger than length, three zeros added"), arguments(123, 5, "00123", "min larger than length, two zeros added"), // min > length (negative) – zeros are added *before* the sign
        arguments(-5, 4, "00-5", "negative number, zeros before sign"), // zero value with padding
        arguments(0, 5, "00000", "zero padded to width 5"), // max int, no padding needed
        arguments(Integer.MAX_VALUE, 5, "2147483647", "max int, min smaller than length"), // max int with padding
        arguments(Integer.MAX_VALUE, 12, "002147483647", "max int, two zeros added"), // min int with padding (zeros before sign)
        arguments(Integer.MIN_VALUE, 13, "00-2147483648", "min int, two zeros before sign"), // FormattingInfo.min == 0 (no padding)
        arguments(7, 0, "7", "min = 0, positive number"), arguments(-7, 0, "-7", "min = 0, negative number"), // FormattingInfo.min negative (treated as no padding)
        arguments(42, -3, "42", "negative min, positive number"), arguments(-42, -1, "-42", "negative min, negative number"), // Large min causing many zeros
        arguments(123, 10, "0000000123", "large min, many zeros"), // Single zero padding (min = length + 1)
        arguments(99, 3, "099", "positive, one zero added"), arguments(-9, 3, "0-9", "negative, one zero before sign"));
    }

    @Test
    void convert_withoutFormattingInfo_returnsPlainString() {
        // given: getFormattingInfo() returns null
        Mockito.doReturn(null).when(converter).getFormattingInfo();
        // when
        String result = converter.convert(42);
        // then
        assertEquals("42", result);
    }

    @Test
    void convert_withFormattingInfo_minLessThanLength_returnsPlainString() {
        // given: formattingInfo.getMin() returns a value smaller than the number length
        Mockito.doReturn(formatInfoMock).when(converter).getFormattingInfo();
        // "42".length() == 2 > 1
        Mockito.when(formatInfoMock.getMin()).thenReturn(1);
        // when
        String result = converter.convert(42);
        // then
        assertEquals("42", result);
    }

    @Test
    void convert_withFormattingInfo_minGreaterThanLength_returnsZeroPaddedString() {
        // given: formattingInfo.getMin() returns a value larger than the number length
        Mockito.doReturn(formatInfoMock).when(converter).getFormattingInfo();
        // need 3 leading zeros for "42"
        Mockito.when(formatInfoMock.getMin()).thenReturn(5);
        // when
        String result = converter.convert(42);
        // then
        assertEquals("00042", result);
    }

    @Test
    void convert_withFormattingInfo_minExactlyLength_returnsPlainString() {
        // given: formattingInfo.getMin() equals the length of the number string
        Mockito.doReturn(formatInfoMock).when(converter).getFormattingInfo();
        // "42".length() == 2
        Mockito.when(formatInfoMock.getMin()).thenReturn(2);
        // when
        String result = converter.convert(42);
        // then
        assertEquals("42", result);
    }

    @Test
    void convert_negativeNumber_withFormattingInfo_padsCorrectly() {
        // given: formattingInfo.getMin() larger than length of "-7"
        Mockito.doReturn(formatInfoMock).when(converter).getFormattingInfo();
        // "-7".length() == 2, need two zeros
        Mockito.when(formatInfoMock.getMin()).thenReturn(4);
        // when
        String result = converter.convert(-7);
        // then
        // Expected: "00-7" (zeros are added before the minus sign as per implementation)
        assertEquals("00-7", result);
    }

    /* -------------------------------------------------------------
     *  Tests where formattingInfo is null
     * ------------------------------------------------------------- */
    @Test
    void convert_withoutFormattingInfo_returnsPlainString_zero() {
        Mockito.doReturn(null).when(converter).getFormattingInfo();
        assertEquals("0", converter.convert(0));
    }

    @Test
    void convert_withoutFormattingInfo_returnsPlainString_positive() {
        Mockito.doReturn(null).when(converter).getFormattingInfo();
        assertEquals("12345", converter.convert(12345));
    }

    @Test
    void convert_withoutFormattingInfo_returnsPlainString_negative() {
        Mockito.doReturn(null).when(converter).getFormattingInfo();
        assertEquals("-7", converter.convert(-7));
    }

    @ParameterizedTest(name = "[{index}] i={0}, min={1} ⇒ {3}")
    @MethodSource("formattingInfoProvider")
    void convert_withFormattingInfo_variousScenarios(int i, int min, String expected, String _desc) {
        // Stub the formatting info
        Mockito.doReturn(formatInfoMock).when(converter).getFormattingInfo();
        Mockito.when(formatInfoMock.getMin()).thenReturn(min);
        // Execute
        String result = converter.convert(i);
        // Verify
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  Exception propagation tests
     * ------------------------------------------------------------- */
    @Test
    void convert_getFormattingInfoThrowsRuntimeException_propagates() {
        Mockito.doThrow(new RuntimeException("boom")).when(converter).getFormattingInfo();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.convert(0));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void convert_getFormattingInfoThrowsRuntimeException_negativeNumber() {
        Mockito.doThrow(new RuntimeException("boom")).when(converter).getFormattingInfo();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.convert(-12345));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void convert_formatInfoGetMinThrowsIllegalStateException_propagates() {
        Mockito.doReturn(formatInfoMock).when(converter).getFormattingInfo();
        Mockito.doThrow(new IllegalStateException("illegal")).when(formatInfoMock).getMin();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.convert(42));
        assertEquals("illegal", ex.getMessage());
    }

    @Test
    void convert_formatInfoGetMinThrowsIllegalStateException_negativeNumber() {
        Mockito.doReturn(formatInfoMock).when(converter).getFormattingInfo();
        Mockito.doThrow(new IllegalStateException("illegal")).when(formatInfoMock).getMin();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.convert(-7));
        assertEquals("illegal", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Extreme min value leading to OutOfMemoryError
     * ------------------------------------------------------------- */
    @Test
    // guard against a test that would otherwise hang or OOM the JVM
    @Timeout(5)
    void convert_formatInfoMinExtreme_causesOutOfMemoryError() {
        Mockito.doReturn(formatInfoMock).when(converter).getFormattingInfo();
        Mockito.when(formatInfoMock.getMin()).thenReturn(Integer.MAX_VALUE);
        // The implementation will try to allocate a huge StringBuilder.
        // We assert that an OutOfMemoryError is thrown.
        assertThrows(OutOfMemoryError.class, () -> converter.convert(1));
    }
}
