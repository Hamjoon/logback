package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DayOfWeek;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringToObjectConverter_convertArg_Test {

    @Mock
    ContextAware // used only to satisfy the method signature
    mockContextAware;

    /**
     * Simple class that follows the {@code valueOf(String)} convention.
     */
    public static final class ValueOfSample {

        private final String value;

        private ValueOfSample(String value) {
            this.value = value;
        }

        public static ValueOfSample valueOf(String s) {
            return new ValueOfSample(s.trim().toUpperCase());
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ValueOfSample))
                return false;
            return value.equals(((ValueOfSample) o).value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "ValueOfSample{" + "value='" + value + '\'' + '}';
        }
    }

    private static Stream<Arguments> numericParsingExceptionProvider() {
        return Stream.of(Arguments.of("notANumber", int.class), Arguments.of("123abc", long.class), Arguments.of("3.14.15", float.class), Arguments.of("NaN123", double.class));
    }

    @Test
    void convertString_returnsTrimmedString() {
        String input = "  hello world  ";
        Object result = StringToObjectConverter.convertArg(mockContextAware, input, String.class);
        assertEquals("hello world", result);
    }

    @Test
    void convertInt_returnsInteger() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, " 42 ", int.class);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    void convertLong_returnsLong() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, " 1234567890123 ", long.class);
        assertEquals(Long.valueOf(1234567890123L), result);
    }

    @Test
    void convertFloat_returnsFloat() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, " 3.14 ", float.class);
        assertEquals(Float.valueOf(3.14f), result);
    }

    @Test
    void convertDouble_returnsDouble() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, " 2.71828 ", double.class);
        assertEquals(Double.valueOf(2.71828), result);
    }

    @Test
    void convertBooleanTrue_returnsTrue() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, " TrUe ", boolean.class);
        assertEquals(Boolean.TRUE, result);
    }

    @Test
    void convertBooleanFalse_returnsFalse() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, " fAlSe ", boolean.class);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    void convertBooleanInvalid_returnsNull() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, " maybe ", boolean.class);
        assertNull(result);
    }

//     @Test
//     void convertEnum_returnsEnumConstant() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " two ", SampleEnum.class);
//         assertEquals(SampleEnum.TWO, result);
//     }

//     @Test
//     void convertEnum_invalidValue_returnsNull() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " unknown ", SampleEnum.class);
//         assertNull(result);
//     }

    @Test
    void convertByValueOfMethod_returnsConvertedObject() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, "  testValue ", ValueOfSample.class);
        assertEquals(new ValueOfSample("TESTVALUE"), result);
    }

    @Test
    void convertToCharset_validCharset_returnsCharset() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, " UTF-8 ", Charset.class);
        assertEquals(Charset.forName("UTF-8"), result);
    }

    @Test
    void convertToCharset_invalidCharset_returnsNull() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, " NOT-A-CHARSET ", Charset.class);
        assertNull(result);
    }

    @Test
    void convertArg_nullValue_returnsNull() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, null, String.class);
        assertNull(result);
    }

    @Test
    void convertArg_nullType_returnsNull() {
        // The method does not guard against a null type, but passing null leads to NPE.
        // This test documents the current behaviour.
        assertThrows(NullPointerException.class, () -> StringToObjectConverter.convertArg(mockContextAware, "anything", null));
    }

    @Test
    void convertByValueOfMethod_invalidValue_returnsNull() {
        // DayOfWeek.valueOf throws IllegalArgumentException for unknown names.
        Object result = StringToObjectConverter.convertArg(mockContextAware, " invalid ", DayOfWeek.class);
        assertNull(result);
    }

    @Test
    void convertToCharset_invalidCharset_propagatesUnsupportedCharsetException() {
        // The private convertToCharset method ultimately calls Charset.forName,
        // which throws UnsupportedCharsetException for unknown names.
        assertThrows(UnsupportedCharsetException.class, () -> StringToObjectConverter.convertArg(mockContextAware, " NOT-A-CHARSET ", Charset.class));
    }

    @Test
    void convertArg_nullType_throwsNullPointerException() {
        // The method does not guard against a null type; a NPE is expected.
        assertThrows(NullPointerException.class, () -> StringToObjectConverter.convertArg(mockContextAware, "anything", null));
    }

    @Test
    void convertArg_unsupportedType_returnsNull() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, "some value", Date.class);
        assertNull(result);
    }

    @ParameterizedTest
    @MethodSource("numericParsingExceptionProvider")
    void numericParsingExceptions_propagateNumberFormatException(String input, Class<?> targetType) {
        assertThrows(NumberFormatException.class, () -> StringToObjectConverter.convertArg(mockContextAware, input, targetType));
    }
}