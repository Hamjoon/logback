package ch.qos.logback.core.rolling.helper;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IntegerTokenConverter_convert_2_Test {

    private IntegerTokenConverter converter;

    private static final Object CUSTOM_OBJECT = new Object() {

        @Override
        public String toString() {
        }
    };

    @BeforeEach
    void setupBeforeEach() {
        // Spy the real instance so we can stub/verify the int‑based convert method.
        converter = spy(new IntegerTokenConverter());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy after each test to avoid cross‑test interference.
        clearInvocations(converter);
    }

    private static Stream<Arguments> integerInputProvider() {
        return Stream.of(Arguments.of(0, "0"), Arguments.of(42, "42"), Arguments.of(-7, "-7"), Arguments.of(Integer.MAX_VALUE, String.valueOf(Integer.MAX_VALUE)), Arguments.of(Integer.MIN_VALUE, String.valueOf(Integer.MIN_VALUE)));
    }

    private static Stream<Arguments> nonIntegerInputProvider() {
        return Stream.of(Arguments.of("test", "Cannot convert test of typejava.lang.String"), Arguments.of(3.14, "Cannot convert 3.14 of typejava.lang.Double"), Arguments.of(CUSTOM_OBJECT, "Cannot convert {customObject=true} of typejava.lang.Object"), Arguments.of(Long.valueOf(123L), "Cannot convert 123 of typejava.lang.Long"), Arguments.of(Short.valueOf((short) 5), "Cannot convert 5 of typejava.lang.Short"), Arguments.of(Byte.valueOf((byte) 2), "Cannot convert 2 of typejava.lang.Byte"), Arguments.of(new BigInteger("999"), "Cannot convert 999 of typejava.math.BigInteger"), Arguments.of(new BigDecimal("3.14"), "Cannot convert 3.14 of typejava.math.BigDecimal"), Arguments.of(Boolean.TRUE, "Cannot convert true of typejava.lang.Boolean"), Arguments.of(new int[] { 1, 2, 3 }, "Cannot convert [I of type[ I"));
    }

//     public String convert(Object obj) {
//         return String.valueOf(i);
//     }

    public String convert(int i) {
        return String.valueOf(i);
    }

    @Test
    void convert_NullArgument_ShouldThrowIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(null));
        assertEquals("Null argument forbidden", ex.getMessage());
    }

    @Test
    void convert_NonIntegerArgument_ShouldThrowIllegalArgumentException() {
        String nonInt = "not an integer";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(nonInt));
        // The message contains the object and its type; we only check the prefix.
        assertTrue(ex.getMessage().startsWith("Cannot convert " + nonInt));
    }

    @Test
    void convert_IntegerArgument_ShouldDelegateToIntConvertAndReturnResult() {
        // Arrange
        Integer input = 42;
        // Stub the int‑based conversion to return a known string.
        doReturn("forty‑two").when(converter).convert(42);
        // Act
        String result = converter.convert(input);
        // Assert
        assertEquals("forty‑two", result);
        // Verify that the int‑based convert method was called exactly once with the correct value.
        verify(converter, times(1)).convert(42);
    }

    @ParameterizedTest(name = "[{index}] Integer {0} should be converted to \"{1}\"")
    @MethodSource("integerInputProvider")
    void convert_IntegerInput_DelegatesToIntConvert(Integer input, String expectedString) {
        // Stub the int‑based conversion to return a known string.
        doReturn(expectedString).when(converter).convert(input.intValue());
        // Act
        String result = converter.convert(input);
        // Assert
        assertEquals(expectedString, result);
        verify(converter, times(1)).convert(input.intValue());
    }

    @ParameterizedTest(name = "[{index}] Non‑Integer input {0} should cause IAE")
    @MethodSource("nonIntegerInputProvider")
    void convert_NonIntegerInput_ShouldThrowIllegalArgumentException(Object input, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(input));
        assertEquals(expectedMessage, ex.getMessage());
    }

    @Test
    void convert_IntegerInput_WhenIntConvertThrows_PropagatesException() {
        // Arrange: make the int‑based conversion throw an IllegalStateException.
        doThrow(new IllegalStateException("int conversion failed")).when(converter).convert(5);
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.convert(Integer.valueOf(5)));
        assertEquals("int conversion failed", ex.getMessage());
        // Verify that the int‑based method was indeed invoked.
        verify(converter, times(1)).convert(5);
    }
}