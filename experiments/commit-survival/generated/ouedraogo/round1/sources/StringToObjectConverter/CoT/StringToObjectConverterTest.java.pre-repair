package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link StringToObjectConverter}.
 *
 * The test class follows the requested steps:
 *
 * 1. **Public method extraction** – listed in the comment block at the top of the file.
 * 2. **Basic test cases** – each public method is exercised with a simple, happy‑path scenario.
 * 3. **Edge‑case & exception identification** – null arguments, whitespace handling, unsupported
 *    charset, invalid numeric strings, boolean values other than “true/false”, etc.
 * 4. **Edge‑case test implementations** – dedicated test methods for the scenarios above.
 * 5. **Merged test file** – a single compilable JUnit‑4 test class.
 *
 * No external mocking frameworks are used; a tiny concrete {@link TestContextAware}
 * implementation records messages that would otherwise be logged by the real Logback
 * {@code ContextAware} implementation.
 */
public class StringToObjectConverterTest {

    /**
     * Simple implementation of {@link ContextAware} that records error messages.
     * All other methods are no‑ops because they are not needed for the tests.
     */
    private static class TestContextAware implements ContextAware {
        final List<String> errorMessages = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {
            errorMessages.add(msg);
        }
        @Override public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " – " + ex.getClass().getSimpleName());
        }
    }

    /** ----------------------------------------------------------------------
     *  1. PUBLIC METHODS OF StringToObjectConverter (extracted)
     *  ----------------------------------------------------------------------
     *
     *  public static boolean canBeBuiltFromSimpleString(Class<?> parameterClass)
     *
     *  public static Object convertArg(ContextAware ca, String val, Class<?> type)
     *
     *  public static Method getValueOfMethod(Class<?> type)
     *
     *  public boolean isBuildableFromSimpleString()
     *
     *  ----------------------------------------------------------------------*/

    /** ----------------------------------------------------------------------
     *  2. BASIC FUNCTIONALITY TESTS
     *  ----------------------------------------------------------------------*/

    @Test
    public void testCanBeBuiltFromSimpleString_Primitive() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_JavaLangClass() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class)); // wrapper lives in java.lang
    }

    @Test
    public void testCanBeBuiltFromSimpleString_ValueOfConvention() {
        // java.lang.Integer has a static valueOf(String) method
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));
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
    public void testCanBeBuiltFromSimpleString_FalseWhenNotBuildable() {
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(Unbuildable.class));
    }

    @Test
    public void testConvertArg_NullValueReturnsNull() {
        TestContextAware ca = new TestContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    @Test
    public void testConvertArg_StringTrimsWhitespace() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "  hello world  ", String.class);
        assertEquals("hello world", result);
    }

    @Test
    public void testConvertArg_IntegerConversion() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 42 ", int.class);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testConvertArg_LongConversion() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 1234567890123 ", long.class);
        assertEquals(Long.valueOf(1234567890123L), result);
    }

    @Test
    public void testConvertArg_FloatConversion() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 3.14 ", float.class);
        assertEquals(Float.valueOf(3.14f), result);
    }

    @Test
    public void testConvertArg_DoubleConversion() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 2.71828 ", double.class);
        assertEquals(Double.valueOf(2.71828), result);
    }

    @Test
    public void testConvertArg_BooleanTrue() {
        TestContextAware ca = new TestContextAware();
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "true", boolean.class));
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "TRUE", boolean.class));
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, " TrUe ", boolean.class));
    }

    @Test
    public void testConvertArg_BooleanFalse() {
        TestContextAware ca = new TestContextAware();
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "false", boolean.class));
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "FALSE", boolean.class));
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "  FaLsE  ", boolean.class));
    }

    @Test
    public void testConvertArg_BooleanInvalidReturnsNull() {
        TestContextAware ca = new TestContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, "yes", boolean.class));
        assertNull(StringToObjectConverter.convertArg(ca, "no", boolean.class));
    }

    @Test(expected = NumberFormatException.class)
    public void testConvertArg_InvalidIntegerThrowsException() {
        TestContextAware ca = new TestContextAware();
        StringToObjectConverter.convertArg(ca, "not_a_number", int.class);
    }

    @Test
    public void testConvertArg_EnumConversion() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "ONE", SampleEnum.class);
        assertEquals(SampleEnum.ONE, result);
    }

    @Test
    public void testConvertArg_ValueOfMethodConversion() {
        TestContextAware ca = new TestContextAware();
        // java.lang.Integer has static Integer valueOf(String)
        Object result = StringToObjectConverter.convertArg(ca, "  99  ", Integer.class);
        assertEquals(Integer.valueOf(99), result);
    }

    @Test
    public void testConvertArg_ValidCharset() {
        TestContextAware ca = new TestContextAware();
        Charset cs = (Charset) StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), cs);
        assertTrue(ca.errorMessages.isEmpty());
    }

    @Test
    public void testConvertArg_InvalidCharsetReturnsNullAndLogsError() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UNSUPPORTED_CHARSET", Charset.class);
        assertNull(result);
        assertFalse(ca.errorMessages.isEmpty());
        assertTrue(ca.errorMessages.get(0).contains("Failed to get charset"));
    }

    @Test
    public void testGetValueOfMethod_Found() throws Exception {
        // java.lang.Integer has a public static valueOf(String) method
        java.lang.reflect.Method m = StringToObjectConverter.getValueOfMethod(Integer.class);
        assertNotNull(m);
        assertEquals("valueOf", m.getName());
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
    }

    @Test
    public void testGetValueOfMethod_NotFound() {
        // java.util.Date does not have a valueOf(String) method
        java.lang.reflect.Method m = StringToObjectConverter.getValueOfMethod(java.util.Date.class);
        assertNull(m);
    }

    @Test
    public void testIsBuildableFromSimpleString_ReturnsFalse() {
        StringToObjectConverter converter = new StringToObjectConverter();
        assertFalse(converter.isBuildableFromSimpleString());
    }

    /** ----------------------------------------------------------------------
     *  3. EDGE‑CASE & EXCEPTION SCENARIOS (identified above)
     *  ----------------------------------------------------------------------*/

    @Test
    public void testConvertArg_WhitespaceOnlyStringForStringType() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "   ", String.class);
        assertEquals("", result); // trimmed to empty string
    }

    @Test
    public void testConvertArg_EnumConversionWithInvalidConstant() {
        TestContextAware ca = new TestContextAware();
        // Enum.valueOf throws IllegalArgumentException for unknown constants
        try {
            StringToObjectConverter.convertArg(ca, "THREE", SampleEnum.class);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected – the method does not swallow the exception
        }
    }

    @Test
    public void testCanBeBuiltFromSimpleString_CustomClassWithStaticValueOf() {
        // Custom class defined below that follows the valueOf convention
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(CustomWithValueOf.class));
    }

    @Test
    public void testConvertArg_CustomClassWithStaticValueOf() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "hello", CustomWithValueOf.class);
        assertTrue(result instanceof CustomWithValueOf);
        assertEquals("hello", ((CustomWithValueOf) result).getValue());
    }

    /** ----------------------------------------------------------------------
     *  4. SUPPORTING TYPES USED IN THE TESTS
     *  ----------------------------------------------------------------------*/

    /** Sample enum for enum‑conversion tests */
    private enum SampleEnum {
        ONE, TWO
    }

    /** Class without any of the recognised conversion mechanisms – used to test negative paths */
    private static final class Unbuildable { }

    /** Custom class that provides a static valueOf(String) method (value‑of convention) */
    private static final class CustomWithValueOf {
        private final String value;

        private CustomWithValueOf(String value) {
            this.value = value;
        }

        public static CustomWithValueOf valueOf(String s) {
            return new CustomWithValueOf(s);
        }

        public String getValue() {
            return value;
        }
    }
}
