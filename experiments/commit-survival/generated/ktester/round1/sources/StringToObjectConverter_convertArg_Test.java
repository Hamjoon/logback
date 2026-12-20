package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringToObjectConverter_convertArg_Test {

    @Mock
    ContextAware // mock used for the ContextAware parameter
    ca;

    /**
     * Class that follows the “valueOf(String)” convention.
     */
    private static final class ValueOfClass {

        private final String value;

        private ValueOfClass(String value) {
            this.value = value;
        }

        public static ValueOfClass valueOf(String s) {
            return new ValueOfClass(s);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ValueOfClass))
                return false;
            return value.equals(((ValueOfClass) o).value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "ValueOfClass{" + "value='" + value + '\'' + '}';
        }
    }

    /**
     * Class whose static valueOf throws an exception (used to test error handling).
     */
    private static final class ValueOfThrows {

        public static ValueOfThrows valueOf(String s) {
            throw new IllegalArgumentException("bad input");
        }
    }

    /**
     * Null Input
     */
    static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, String.class, null));
    }

    /**
     * String conversion (including empty‑string case).
     */
    static Stream<Arguments> stringConversionProvider() {
        return Stream.of(// normal trimming
        Arguments.of("  hello world  ", String.class, "hello world"), // only whitespace -> empty string
        Arguments.of("   ", String.class, ""));
    }

    /**
     * Primitive numeric conversions.
     */
    static Stream<Arguments> primitiveNumericProvider() {
        return Stream.of(Arguments.of(" 42 ", int.class, 42), Arguments.of(" 1234567890123 ", long.class, 1234567890123L), Arguments.of(" 3.14 ", float.class, 3.14f), Arguments.of(" 2.71828 ", double.class, 2.71828));
    }

    /**
     * Boolean conversion – true / false (including whitespace handling).
     */
    static Stream<Arguments> booleanConversionProvider() {
        return Stream.of(Arguments.of("TrUe", boolean.class, true), Arguments.of("FALSE", boolean.class, false), Arguments.of("   true   ", boolean.class, true), Arguments.of("   FALSE   ", boolean.class, false));
    }

    /**
     * Boolean conversion – invalid value should yield null.
     */
    static Stream<Arguments> booleanInvalidProvider() {
        return Stream.of(Arguments.of("yes", boolean.class, null));
    }

    /**
     * Enum conversion – valid and invalid constants.
     */
//     static Stream<Arguments> enumConversionProvider() {
//         return Stream.of(// valid constant (case‑insensitive handling is performed by the converter)
//         Arguments.of("ONE", SampleEnum.class, SampleEnum.ONE), // invalid constant – should result in null
//         Arguments.of("THREE", SampleEnum.class, null));
//     }

    /**
     * Value‑of convention – successful conversion and exception case.
     */
    static Stream<Arguments> valueOfConventionProvider() {
        return Stream.of(// normal case
        Arguments.of("custom-value", ValueOfClass.class, new ValueOfClass("custom-value")), // static valueOf throws – converter should return null
        Arguments.of("bad-input", ValueOfThrows.class, null));
    }

    /**
     * Charset conversion – supported and unsupported.
     */
    static Stream<Arguments> charsetProvider() {
        return Stream.of(Arguments.of("UTF-8", Charset.class, Charset.forName("UTF-8")), // unsupported charset – the converter returns null (it catches the exception internally)
        Arguments.of("UNSUPPORTED-CHARSET", Charset.class, null));
    }

    /**
     * Unsupported target type – should return null.
     */
    static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of("some text", java.util.Date.class, null));
    }

    /**
     * Empty‑string to primitive int – expect NumberFormatException.
     */
    static Stream<Arguments> emptyStringToPrimitiveProvider() {
        return Stream.of(Arguments.of("   ", int.class));
    }

    /**
     * Numeric invalid format – expect NumberFormatException.
     */
    static Stream<Arguments> numericInvalidFormatProvider() {
        return Stream.of(Arguments.of("12a34", long.class), Arguments.of("3,141", float.class));
    }

    /**
     * Numeric overflow – int overflow throws, double overflow yields Infinity.
     */
    static Stream<Arguments> numericOverflowProvider() {
        return Stream.of(// int overflow
        Arguments.of("2147483648", int.class, NumberFormatException.class), // double overflow – results in POSITIVE_INFINITY
        Arguments.of("1.7976931348623157E309", double.class, Double.POSITIVE_INFINITY));
    }

    /**
     * Wrapper type conversion – Integer and Boolean wrappers.
     */
    static Stream<Arguments> wrapperConversionProvider() {
        return Stream.of(Arguments.of("  256 ", Integer.class, 256), Arguments.of("TrUe", Boolean.class, true));
    }

    /**
     * Null type argument – should throw NullPointerException.
     */
    static Stream<Arguments> nullTypeProvider() {
        return Stream.of(Arguments.of("any", null));
    }

    @Test
    void whenValueIsNull_thenReturnNull() {
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    @Test
    void whenTargetIsString_thenReturnTrimmedString() {
        String result = (String) StringToObjectConverter.convertArg(ca, "  hello  ", String.class);
        assertEquals("hello", result);
    }

    @Test
    void whenTargetIsInt_thenReturnInteger() {
        Integer result = (Integer) StringToObjectConverter.convertArg(ca, " 42 ", int.class);
        assertEquals(42, result);
    }

    @Test
    void whenTargetIsLong_thenReturnLong() {
        Long result = (Long) StringToObjectConverter.convertArg(ca, " 1234567890123 ", long.class);
        assertEquals(1234567890123L, result);
    }

    @Test
    void whenTargetIsFloat_thenReturnFloat() {
        Float result = (Float) StringToObjectConverter.convertArg(ca, " 3.14 ", float.class);
        assertEquals(3.14f, result);
    }

    @Test
    void whenTargetIsDouble_thenReturnDouble() {
        Double result = (Double) StringToObjectConverter.convertArg(ca, " 2.71828 ", double.class);
        assertEquals(2.71828, result);
    }

    @Test
    void whenTargetIsBoolean_andValueIsTrue_thenReturnTrue() {
        Boolean result = (Boolean) StringToObjectConverter.convertArg(ca, "TrUe", boolean.class);
        assertTrue(result);
    }

    @Test
    void whenTargetIsBoolean_andValueIsFalse_thenReturnFalse() {
        Boolean result = (Boolean) StringToObjectConverter.convertArg(ca, "FALSE", boolean.class);
        assertFalse(result);
    }

//     @Test
//     void whenTargetIsEnum_thenReturnCorrespondingEnumConstant() {
//         SampleEnum result = (SampleEnum) StringToObjectConverter.convertArg(ca, "foo", SampleEnum.class);
//         assertEquals(SampleEnum.FOO, result);
//     }

    @Test
    void whenTargetFollowsValueOfConvention_thenInvokeValueOf() {
        ValueOfClass expected = new ValueOfClass("test");
        ValueOfClass result = (ValueOfClass) StringToObjectConverter.convertArg(ca, "test", ValueOfClass.class);
        assertEquals(expected, result);
    }

    @Test
    void whenTargetIsCharset_thenReturnCorrespondingCharset() {
        Charset result = (Charset) StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), result);
    }

    @Test
    void whenCharsetIsUnsupported_thenPropagateException() {
        assertThrows(UnsupportedCharsetException.class, () -> StringToObjectConverter.convertArg(ca, "UNSUPPORTED-CHARSET", Charset.class));
    }

    @Test
    void whenTypeIsUnsupported_thenReturnNull() {
        Object result = StringToObjectConverter.convertArg(ca, "some value", Object.class);
        assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] val=''{0}'' → ''{2}''")
    @MethodSource("stringConversionProvider")
    void whenTargetIsString_thenReturnTrimmed(String val, Class<?> type, String expected) {
        Object result = StringToObjectConverter.convertArg(ca, val, type);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] val=''{0}'' → {2}")
    @MethodSource("primitiveNumericProvider")
    void whenTargetIsPrimitiveNumeric_thenReturnParsedValue(String val, Class<?> type, Number expected) {
        Object result = StringToObjectConverter.convertArg(ca, val, type);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] val=''{0}'' → {2}")
    @MethodSource("booleanConversionProvider")
    void whenTargetIsBoolean_andValueIsValid_thenReturnBoolean(String val, Class<?> type, Boolean expected) {
        Object result = StringToObjectConverter.convertArg(ca, val, type);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] val=''{0}'' → null")
    @MethodSource("booleanInvalidProvider")
    void whenTargetIsBoolean_andValueIsInvalid_thenReturnNull(String val, Class<?> type, Object expected) {
        Object result = StringToObjectConverter.convertArg(ca, val, type);
        assertNull(result);
    }

//     @ParameterizedTest(name = "[{index}] enum ''{0}'' → {2}")
//     @MethodSource("enumConversionProvider")
//     void whenTargetIsEnum_thenConvertOrReturnNull(String val, Class<?> type, SampleEnum expected) {
//         Object result = StringToObjectConverter.convertArg(ca, val, type);
//         assertEquals(expected, result);
//     }

    @ParameterizedTest(name = "[{index}] charset ''{0}'' → {2}")
    @MethodSource("charsetProvider")
    void whenTargetIsCharset_thenConvertOrReturnNull(String val, Class<?> type, Charset expected) {
        Object result = StringToObjectConverter.convertArg(ca, val, type);
        assertEquals(expected, result);
    }

    @Test
    void whenEmptyStringAndTargetIsString_thenReturnEmptyString() {
        Object result = StringToObjectConverter.convertArg(ca, "   ", String.class);
        assertEquals("", result);
    }

    @ParameterizedTest(name = "[{index}] empty string to primitive int → NFE")
    @MethodSource("emptyStringToPrimitiveProvider")
    void whenEmptyStringAndTargetIsPrimitiveInt_thenThrowNumberFormatException(String val, Class<?> type) {
        assertThrows(NumberFormatException.class, () -> StringToObjectConverter.convertArg(ca, val, type));
    }

    @ParameterizedTest(name = "[{index}] invalid numeric ''{0}'' → NFE")
    @MethodSource("numericInvalidFormatProvider")
    void whenNumericStringInvalidFormat_thenThrowNumberFormatException(String val, Class<?> type) {
        assertThrows(NumberFormatException.class, () -> StringToObjectConverter.convertArg(ca, val, type));
    }

    @Test
    void whenIntOverflow_thenThrowNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> StringToObjectConverter.convertArg(ca, "2147483648", int.class));
    }

    @Test
    void whenDoubleOverflow_thenReturnInfinity() {
        Object result = StringToObjectConverter.convertArg(ca, "1.7976931348623157E309", double.class);
        assertTrue(result instanceof Double);
        Double d = (Double) result;
        assertTrue(Double.isInfinite(d) && d > 0);
    }

    @ParameterizedTest(name = "[{index}] wrapper ''{0}'' → {2}")
    @MethodSource("wrapperConversionProvider")
    void whenTargetIsWrapper_thenConvertViaValueOf(String val, Class<?> type, Object expected) {
        Object result = StringToObjectConverter.convertArg(ca, val, type);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] null type argument → NPE")
    @MethodSource("nullTypeProvider")
    void whenTypeArgumentIsNull_thenThrowNullPointerException(String val, Class<?> type) {
        assertThrows(NullPointerException.class, () -> StringToObjectConverter.convertArg(ca, val, type));
    }
}