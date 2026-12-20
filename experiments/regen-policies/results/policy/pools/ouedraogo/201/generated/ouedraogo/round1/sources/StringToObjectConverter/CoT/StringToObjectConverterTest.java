package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Test suite for {@link StringToObjectConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures extraction (documented in comments).</li>
 *   <li>Basic functional verification of each public method.</li>
 *   <li>Edge‑case handling such as null inputs, whitespace trimming, case‑insensitive
 *       boolean parsing, unknown target types, and unsupported charset handling.</li>
 *   <li>Verification of side‑effects on {@link ContextAware} (info / error messages).</li>
 * </ul>
 */
public class StringToObjectConverterTest {

    /** -----------------------------------------------------------------------
     *  Helper implementation of {@link ContextAware} used to capture log messages.
     *  -------------------------------------------------------------------- */
    private static class SimpleContextAware implements ContextAware {
        private final List<String> infos = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();
        private Context context;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) { /* not needed for tests */ }

        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " - " + ex); }

        @Override public void addWarn(String msg) { /* not needed */ }
        @Override public void addWarn(String msg, Throwable ex) { /* not needed */ }

        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " - " + ex); }

        List<String> getInfos() { return infos; }
        List<String> getErrors() { return errors; }
    }

    /** -----------------------------------------------------------------------
     *  Sample enum used for enum conversion tests.
     *  -------------------------------------------------------------------- */
    private enum SampleEnum {
        RED, GREEN, BLUE
    }

    /** -----------------------------------------------------------------------
     *  Sample class that follows the "valueOf(String)" convention.
     *  -------------------------------------------------------------------- */
    public static class ValueOfSample {
        private final String value;

        private ValueOfSample(String value) {
            this.value = value;
        }

        public static ValueOfSample valueOf(String s) {
            return new ValueOfSample("converted:" + s);
        }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ValueOfSample)) return false;
            ValueOfSample that = (ValueOfSample) o;
            return value.equals(that.value);
        }

        @Override public int hashCode() {
            return value.hashCode();
        }

        @Override public String toString() {
            return value;
        }
    }

    // -------------------------------------------------------------------------
    // 1. Public method signatures (documented for reference)
    // -------------------------------------------------------------------------
    // public static boolean canBeBuiltFromSimpleString(Class<?> parameterClass)
    // public static Object convertArg(ContextAware ca, String val, Class<?> type)
    // public static Method getValueOfMethod(Class<?> type)
    // public static boolean followsTheValueOfConvention(Class<?> parameterClass)

    // -------------------------------------------------------------------------
    // 2. Basic functional tests
    // -------------------------------------------------------------------------

    @Test
    public void testCanBeBuiltFromSimpleString_Primitive() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_JavaLang() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_ValueOfConvention() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfSample.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_Enum() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(SampleEnum.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_Charset() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Charset.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_OtherClass() {
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(java.util.Date.class));
    }

    // -------------------------------------------------------------------------
    // convertArg basic cases
    // -------------------------------------------------------------------------

    @Test
    public void testConvertArg_NullValueReturnsNull() {
        SimpleContextAware ca = new SimpleContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    @Test
    public void testConvertArg_StringTrimsWhitespace() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "  hello  ", String.class);
        assertEquals("hello", result);
    }

    @Test
    public void testConvertArg_PrimitiveInteger() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 42 ", int.class);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testConvertArg_PrimitiveLong() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 1234567890123 ", long.class);
        assertEquals(Long.valueOf(1234567890123L), result);
    }

    @Test
    public void testConvertArg_PrimitiveFloat() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 3.14 ", float.class);
        assertEquals(Float.valueOf(3.14f), result);
    }

    @Test
    public void testConvertArg_PrimitiveDouble() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 2.71828 ", double.class);
        assertEquals(Double.valueOf(2.71828), result);
    }

    @Test
    public void testConvertArg_BooleanTrueCaseInsensitive() {
        SimpleContextAware ca = new SimpleContextAware();
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "TrUe", boolean.class));
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "fAlSe", boolean.class));
    }

    @Test
    public void testConvertArg_BooleanInvalidReturnsNull() {
        SimpleContextAware ca = new SimpleContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, "yes", boolean.class));
    }

    @Test
    public void testConvertArg_EnumConversion() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "GREEN", SampleEnum.class);
        assertEquals(SampleEnum.GREEN, result);
    }

    @Test
    public void testConvertArg_ValueOfConvention() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "myValue", ValueOfSample.class);
        assertEquals(new ValueOfSample("converted:myValue"), result);
    }

    @Test
    public void testConvertArg_CharsetValid() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), result);
    }

    @Test
    public void testConvertArg_CharsetNullStringMapsToDefault() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, CoreConstants.NULL_STR, Charset.class);
        assertEquals(Charset.defaultCharset(), result);
        // Verify that an informational message was added.
        assertFalse(ca.getInfos().isEmpty());
        assertTrue(ca.getInfos().get(0).contains("Converting the string \"null\""));
    }

    @Test
    public void testConvertArg_CharsetUnsupported() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UNSUPPORTED_CHARSET_123", Charset.class);
        assertNull(result);
        // Verify that an error was recorded.
        assertFalse(ca.getErrors().isEmpty());
        assertTrue(ca.getErrors().get(0).contains("Failed to get charset"));
    }

    @Test
    public void testConvertArg_UnsupportedTargetTypeReturnsNull() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "anything", java.util.Date.class);
        assertNull(result);
    }

    // -------------------------------------------------------------------------
    // getValueOfMethod and followsTheValueOfConvention edge cases
    // -------------------------------------------------------------------------

    @Test
    public void testGetValueOfMethod_ReturnsMethodWhenPresent() throws Exception {
        Method m = StringToObjectConverter.getValueOfMethod(ValueOfSample.class);
        assertNotNull(m);
        assertEquals("valueOf", m.getName());
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
    }

    @Test
    public void testGetValueOfMethod_ReturnsNullWhenAbsent() {
        Method m = StringToObjectConverter.getValueOfMethod(java.util.Date.class);
        assertNull(m);
    }

    @Test
    public void testFollowsTheValueOfConvention_TrueWhenStaticValueOfExists() {
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(ValueOfSample.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_FalseWhenNoValueOf() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(java.util.Date.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_FalseWhenValueOfIsNotStatic() {
        class NonStaticValueOf {
            public NonStaticValueOf valueOf(String s) { return null; }
        }
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(NonStaticValueOf.class));
    }

    // -------------------------------------------------------------------------
    // Additional edge cases for convertArg
    // -------------------------------------------------------------------------

    @Test
    public void testConvertArg_WhitespaceOnlyStringReturnsEmptyForStringTarget() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "   ", String.class);
        assertEquals("", result);
    }

    @Test
    public void testConvertArg_NumberFormatExceptionIsPropagatedAsRuntimeException() {
        SimpleContextAware ca = new SimpleContextAware();
        try {
            StringToObjectConverter.convertArg(ca, "notANumber", int.class);
            fail("Expected NumberFormatException");
        } catch (NumberFormatException e) {
            // expected – the method does not catch the exception, so it propagates
        }
    }

    @Test
    public void testConvertArg_ValueOfMethodInvocationFailureLogsError() {
        // Create a class whose valueOf throws an exception
        class BadValueOf {
            public static BadValueOf valueOf(String s) {
                throw new IllegalArgumentException("bad value");
            }
        }

        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "anything", BadValueOf.class);
        assertNull(result);
        assertFalse(ca.getErrors().isEmpty());
        assertTrue(ca.getErrors().get(0).contains("Failed to invoke"));
    }

    // -------------------------------------------------------------------------
    // Helper method to keep the test file tidy (not part of the public API)
    // -------------------------------------------------------------------------

    private static boolean isNullOrEmpty(String s) {
        return s == null || s.isEmpty();
    }
}
