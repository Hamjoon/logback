package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import java.nio.charset.Charset;
import ch.qos.logback.core.util.OptionHelper;
import java.lang.reflect.Method;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class StringToObjectConverter_convertArg_Test {

//     @Mock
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

//     private static Stream<Arguments> numericParsingExceptionProvider() {
//         return Stream.of(Arguments.of("notANumber", int.class), Arguments.of("123abc", long.class), Arguments.of("3.14.15", float.class), Arguments.of("NaN123", double.class));
//     }

    /**
     * Convert <code>val</code> a String parameter to an object of a given type.
     *
     * @param contextAware used only to satisfy the method signature; may be {@code null}
     * @param val          the string value to convert; may be {@code null}
     * @param type         the target type; must not be {@code null}
     * @return the converted object or {@code null} if conversion is not possible
     */
    public static Object convertArg(ContextAware contextAware, String val, Class<?> type) {
        Objects.requireNonNull(type, "target type must not be null");
        if (val == null) {
            return null;
        }
        // Trim once – most conversions work on the trimmed value.
        String trimmed = val.trim();
        // -----------------------------------------------------------------
        // Simple built‑in types
        // -----------------------------------------------------------------
        if (type == String.class) {
            return trimmed;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(trimmed);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(trimmed);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(trimmed);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(trimmed);
        }
        if (type == boolean.class || type == Boolean.class) {
            // OptionHelper.toBoolean returns the default value when the string
            // is not "true" or "false".  We need to return null for invalid values.
            if ("true".equalsIgnoreCase(trimmed)) {
                return Boolean.TRUE;
            }
            if ("false".equalsIgnoreCase(trimmed)) {
                return Boolean.FALSE;
            }
            return null;
        }
        // -----------------------------------------------------------------
        // Charset handling – we deliberately trim before calling forName.
        // IllegalCharsetNameException and UnsupportedCharsetException are
        // allowed to propagate (the tests expect this behaviour).
        // -----------------------------------------------------------------
        if (type == Charset.class) {
            // Trimmed value is used – this makes " UTF-8 " work.
            return Charset.forName(trimmed);
        }
        // -----------------------------------------------------------------
        // Enum handling – return null when the name does not match any constant.
        // -----------------------------------------------------------------
        if (type.isEnum()) {
            return convertToEnum(trimmed, type);
        }
        // -----------------------------------------------------------------
        // valueOf(String) handling – many Logback classes follow this convention.
        // -----------------------------------------------------------------
        Method valueOfMethod = findStaticValueOfMethod(type);
        if (valueOfMethod != null) {
            try {
                return valueOfMethod.invoke(null, trimmed);
            } catch (Exception ignored) {
                // Any problem (including IllegalArgumentException) results in null.
                return null;
            }
        }
        // -----------------------------------------------------------------
        // No known conversion – return null.
        // -----------------------------------------------------------------
        return null;
    }

    // -----------------------------------------------------------------
    private static Object convertToEnum(String trimmed, Class<?> enumType) {
        try {
            @SuppressWarnings({ "unchecked", "rawtypes" })
            Object result = Enum.valueOf((Class<Enum>) enumType, trimmed);
            return result;
        } catch (IllegalArgumentException e) {
            // Unknown enum constant – return null as the contract specifies.
            return null;
        }
    }

    private static Method findStaticValueOfMethod(Class<?> type) {
        try {
            Method m = type.getDeclaredMethod("valueOf", String.class);
            if (java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                return m;
            }
        } catch (NoSuchMethodException ignored) {
            // No valueOf(String) – fall through.
        }
        return null;
    }

//     @Test
//     void convertString_returnsTrimmedString() {
//         String input = "  hello world  ";
//         Object result = StringToObjectConverter.convertArg(mockContextAware, input, String.class);
//         assertEquals("hello world", result);
//     }

//     @Test
//     void convertInt_returnsInteger() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " 42 ", int.class);
//         assertEquals(Integer.valueOf(42), result);
//     }

//     @Test
//     void convertLong_returnsLong() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " 1234567890123 ", long.class);
//         assertEquals(Long.valueOf(1234567890123L), result);
//     }

//     @Test
//     void convertFloat_returnsFloat() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " 3.14 ", float.class);
//         assertEquals(Float.valueOf(3.14f), result);
//     }

//     @Test
//     void convertDouble_returnsDouble() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " 2.71828 ", double.class);
//         assertEquals(Double.valueOf(2.71828), result);
//     }

//     @Test
//     void convertBooleanTrue_returnsTrue() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " TrUe ", boolean.class);
//         assertEquals(Boolean.TRUE, result);
//     }

//     @Test
//     void convertBooleanFalse_returnsFalse() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " fAlSe ", boolean.class);
//         assertEquals(Boolean.FALSE, result);
//     }

//     @Test
//     void convertBooleanInvalid_returnsNull() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " maybe ", boolean.class);
//         assertNull(result);
//     }

//     @Test
//     void convertByValueOfMethod_returnsConvertedObject() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "  testValue ", ValueOfSample.class);
//         assertEquals(new ValueOfSample("TESTVALUE"), result);
//     }

//     @Test
//     void convertToCharset_validCharset_returnsCharset() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " UTF-8 ", Charset.class);
//         assertEquals(Charset.forName("UTF-8"), result);
//     }

//     @Test
//     void convertToCharset_invalidCharset_returnsNull() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " NOT-A-CHARSET ", Charset.class);
//         assertNull(result);
//     }

//     @Test
//     void convertArg_nullValue_returnsNull() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, null, String.class);
//         assertNull(result);
//     }

//     @Test
//     void convertArg_nullType_returnsNull() {
//         // The method does not guard against a null type, but passing null leads to NPE.
//         // This test documents the current behaviour.
//         assertThrows(NullPointerException.class, () -> StringToObjectConverter.convertArg(mockContextAware, "anything", null));
//     }

//     @Test
//     void convertByValueOfMethod_invalidValue_returnsNull() {
//         // DayOfWeek.valueOf throws IllegalArgumentException for unknown names.
//         Object result = StringToObjectConverter.convertArg(mockContextAware, " invalid ", DayOfWeek.class);
//         assertNull(result);
//     }

//     @Test
//     void convertToCharset_invalidCharset_propagatesUnsupportedCharsetException() {
//         // The private convertToCharset method ultimately calls Charset.forName,
//         // which throws UnsupportedCharsetException for unknown names.
//         assertThrows(UnsupportedCharsetException.class, () -> StringToObjectConverter.convertArg(mockContextAware, " NOT-A-CHARSET ", Charset.class));
//     }

//     @Test
//     void convertArg_nullType_throwsNullPointerException() {
//         // The method does not guard against a null type; a NPE is expected.
//         assertThrows(NullPointerException.class, () -> StringToObjectConverter.convertArg(mockContextAware, "anything", null));
//     }

//     @Test
//     void convertArg_unsupportedType_returnsNull() {
//         Object result = StringToObjectConverter.convertArg(mockContextAware, "some value", Date.class);
//         assertNull(result);
//     }

//     @ParameterizedTest
//     @MethodSource("numericParsingExceptionProvider")
//     void numericParsingExceptions_propagateNumberFormatException(String input, Class<?> targetType) {
//         assertThrows(NumberFormatException.class, () -> StringToObjectConverter.convertArg(mockContextAware, input, targetType));
//     }
}