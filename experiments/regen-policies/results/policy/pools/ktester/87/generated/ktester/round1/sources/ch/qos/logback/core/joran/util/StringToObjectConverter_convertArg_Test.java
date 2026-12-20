import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.awt.Color;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAware;

@ExtendWith(MockitoExtension.class)
class StringToObjectConverter_convertArg_Test {

    // used as the first argument of convertArg
    @Mock
    ContextAware mockContextAware;

    class Unsupported {
    }

//     class Unsupported {
    }

    /**
     * Simple class that follows the “valueOf(String)” convention.
     */
    static final class SampleValueOf {

        private final String value;

        private SampleValueOf(String value) {
            this.value = value;
        }

        static SampleValueOf valueOf(String s) {
            return new SampleValueOf(s);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof SampleValueOf))
                return false;
            SampleValueOf that = ((SampleValueOf) (o));
            return value.equals(that.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return ((("SampleValueOf{" + "value='") + value) + '\'') + '}';
        }
    }

//     class Unsupported {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us via the @Mock annotation.
        // Ensure the mock does not throw UnexpectedInvocation errors.
        reset(mockContextAware);
    }

    static Stream<Arguments> stringConversionProvider() {
        return Stream.of(Arguments.of("  hello world  ", "hello world"), Arguments.of("", ""), Arguments.of("   ", ""));
    }

    static Stream<Arguments> primitiveNumericProvider() {
        return Stream.of(Arguments.of(42, " 42 ", int.class), Arguments.of(Long.MIN_VALUE, "-9223372036854775808", long.class), Arguments.of(Float.MAX_VALUE, "3.4028235e38", float.class), Arguments.of(-Double.MAX_VALUE, "-1.7976931348623157E308", double.class));
    }

    static Stream<Arguments> booleanConversionProvider() {
        // unsupported literal → null
        return Stream.of(Arguments.of("TRUE", Boolean.TRUE), Arguments.of("false", Boolean.FALSE), Arguments.of("yes", null));
    }

    static Stream<Arguments> valueOfConventionProvider() {
        // Integer.class uses Integer.valueOf(String)
        // Hexadecimal literal supported by Integer.valueOf
        // LocalDate follows the valueOf convention (static LocalDate.parse)
        // Sample custom class defined in this test file
        return Stream.of(Arguments.of(12345, "12345", Integer.class), Arguments.of(255, "0xFF", Integer.class), Arguments.of(LocalDate.of(2023, 1, 1), "2023-01-01", LocalDate.class), Arguments.of(new SampleValueOf("sample"), "sample", SampleValueOf.class));
    }

    static Stream<Arguments> charsetConversionProvider() {
        return Stream.of(Arguments.of("UTF-8", StandardCharsets.UTF_8), Arguments.of("ISO-8859-1", Charset.forName("ISO-8859-1")), Arguments.of("UNKNOWN-CHARSET", null));
    }

    static Stream<Arguments> whitespaceHandlingProvider() {
        return Stream.of(Arguments.of(7, "   7   ", int.class), Arguments.of(Boolean.TRUE, "   true   ", boolean.class));
    }

    static Stream<Arguments> invalidNumericProvider() {
        return Stream.of(Arguments.of("12a34", int.class), Arguments.of("1.2.3", double.class));
    }

    // -----------------------------------------------------------------
//     @Test
//     void convertStringToString() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "  hello  ", String.class);
//         assertEquals("hello", result);
//     }

//     @Test
//     void convertStringToInt() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " 42 ", int.class);
//         assertEquals(42, result);
//     }

//     @Test
//     void convertStringToLong() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "  1234567890123  ", long.class);
//         assertEquals(1234567890123L, result);
//     }

//     @Test
//     void convertStringToFloat() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " 3.14 ", float.class);
//         assertEquals(3.14F, result);
//     }

//     @Test
//     void convertStringToDouble() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "  2.71828  ", double.class);
//         assertEquals(2.71828, result);
//     }

//     @Test
//     void convertStringToBooleanTrue() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " TrUe ", boolean.class);
//         assertEquals(Boolean.TRUE, result);
//     }

//     @Test
//     void convertStringToBooleanFalse() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " fAlSe ", boolean.class);
//         assertEquals(Boolean.FALSE, result);
//     }

//     @Test
//     void convertStringToBooleanInvalidReturnsNull() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " notABool ", boolean.class);
//         assertNull(result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void convertStringToEnum() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " red ", Color.class);
//         assertEquals(Color.RED, result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void convertStringUsingValueOfConvention() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "sample", SampleValueOf.class);
//         assertEquals(new SampleValueOf("sample"), result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void convertStringToCharset() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "UTF-8", Charset.class);
//         assertTrue(result instanceof Charset);
//         assertEquals(Charset.forName("UTF-8"), result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void convertNullValueReturnsNull() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, null, String.class);
//         assertNull(result);
//     }

//     @Test
//     void convertEmptyStringTrimmed() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "   ", String.class);
//         assertEquals("", result);
//     }

//     @Test
//     void convertUnsupportedTypeReturnsNull() {
//         class Unsupported {
//         }
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "anything", Unsupported.class);
//         assertNull(result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void primitiveConversionDoesNotTouchContextAware() {
//         StringToObjectConverter.convertArg(mockContextAware, "123", int.class);
//         verifyNoInteractions(mockContextAware);
//     }

//     @Test
//     void enumConversionDoesNotTouchContextAware() {
//         StringToObjectConverter.convertArg(mockContextAware, "GREEN", Color.class);
//         verifyNoInteractions(mockContextAware);
//     }

//     @Test
//     void charsetConversionMayTouchContextAwareButWeDoNotAssertInteraction() {
//         // The implementation may log errors via ContextAware; we only care that it returns a Charset.
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "ISO-8859-1", Charset.class);
//         assertEquals(Charset.forName("ISO-8859-1"), result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void convertNullValueReturnsNullRegardlessOfTargetType() {
//         Object result = StringToObjectConverter.convertArg(null, null, String.class);
//         assertNull(result, "When val is null the method must return null irrespective of the target type");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] val=''{0}'' → expected=''{1}''")
//     @MethodSource("stringConversionProvider")
//     void stringConversion(String raw, String expected) {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, raw, String.class);
//         assertEquals(expected, result);
//         // No interaction with ContextAware for plain String conversion
//         verifyNoInteractions(mockContextAware);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] type={2} val=''{1}'' → expected={0}")
//     @MethodSource("primitiveNumericProvider")
//     void primitiveNumericConversion(Object expected, String raw, Class<?> targetType) {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, raw, targetType);
//         assertEquals(expected, result);
//         verifyNoInteractions(mockContextAware);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] val=''{0}'' → expected={1}")
//     @MethodSource("booleanConversionProvider")
//     void booleanConversion(String raw, Object expected) {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, raw, boolean.class);
//         assertEquals(expected, result);
//         verifyNoInteractions(mockContextAware);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void enumConversionCaseSensitiveSuccess() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "MONDAY", DayOfWeek.class);
//         assertEquals(DayOfWeek.MONDAY, result);
//         verifyNoInteractions(mockContextAware);
//     }

//     @Test
//     void enumConversionCaseSensitiveFailureReturnsNull() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "monday", DayOfWeek.class);
//         assertNull(result);
//         verifyNoInteractions(mockContextAware);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] type={2} val=''{1}'' → expected={0}")
//     @MethodSource("valueOfConventionProvider")
//     void valueOfConventionConversion(Object expected, String raw, Class<?> targetType) {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, raw, targetType);
//         assertEquals(expected, result);
//         // The conversion may log errors via ContextAware; we do not assert interaction.
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] val=''{0}'' → expected={1}")
//     @MethodSource("charsetConversionProvider")
//     void charsetConversion(String raw, Charset expected) {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, raw, Charset.class);
//         if (expected == null) {
//             assertNull(result);
//         } else {
//             assertTrue(result instanceof Charset);
//             assertEquals(expected, result);
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] type={2} raw=''{1}'' → expected={0}")
//     @MethodSource("whitespaceHandlingProvider")
//     void whitespaceHandling(Object expected, String raw, Class<?> targetType) {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, raw, targetType);
//         assertEquals(expected, result);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] type={2} raw=''{1}'' → throws NumberFormatException")
//     @MethodSource("invalidNumericProvider")
//     void invalidNumericFormatThrows(String raw, Class<?> targetType) {
//         assertThrows(NumberFormatException.class, () -> StringToObjectConverter.convertArg(mockContextAware, raw, targetType));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void unsupportedTypeReturnsNull() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "some text", Date.class);
//         assertNull(result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void nullTypeParameterThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> StringToObjectConverter.convertArg(mockContextAware, "some", null));
//     }
}