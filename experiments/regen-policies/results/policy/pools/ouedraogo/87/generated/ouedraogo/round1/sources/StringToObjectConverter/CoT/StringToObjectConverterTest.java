package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.util.EnumSet;

import static org.junit.Assert.*;

public class StringToObjectConverterTest {

    /** Simple concrete implementation of {@link ContextAware} used for testing. */
    private static class TestContextAware implements ContextAware {
        private final StringBuilder info = new StringBuilder();
        private final StringBuilder error = new StringBuilder();

        @Override public void setContext(Context context) { /* no‑op */ }
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { info.append(msg); }
        @Override public void addInfo(String msg, Throwable ex) { info.append(msg); }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { error.append(msg); }
        @Override public void addError(String msg, Throwable ex) { error.append(msg); }

        String getInfo() { return info.toString(); }
        String getError() { return error.toString(); }
    }

    /** Sample enum used for enum‑related tests. */
    private enum TestEnum { ONE, TWO }

    /** A class that does **not** follow the valueOf(String) convention. */
    private static class NoValueOf { }

    /* ---------------------------------------------------------------------- */
    /*                     PUBLIC METHOD SIGNATURE LISTING                     */
    /* ---------------------------------------------------------------------- */
    // static public boolean canBeBuiltFromSimpleString(Class<?> parameterClass)
    // static public Object convertArg(ContextAware ca, String val, Class<?> type)
    // static public Method getValueOfMethod(Class<?> type)
    // static public boolean followsTheValueOfConvention(Class<?> parameterClass)

    /* ---------------------------------------------------------------------- */
    /*                              BASIC TESTS                               */
    /* ---------------------------------------------------------------------- */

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
        // Integer has a static valueOf(String) method
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_Enum() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(TestEnum.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_Charset() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Charset.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_NonBuildable() {
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(NoValueOf.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(java.util.Date.class));
    }

    @Test(expected = NullPointerException.class)
    public void testCanBeBuiltFromSimpleString_NullArgument() {
        StringToObjectConverter.canBeBuiltFromSimpleString(null);
    }

    @Test
    public void testConvertArg_NullValueReturnsNull() {
        TestContextAware ca = new TestContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    @Test
    public void testConvertArg_StringTrimming() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "  hello  ", String.class);
        assertEquals("hello", result);
    }

    @Test
    public void testConvertArg_PrimitiveTypes() {
        TestContextAware ca = new TestContextAware();
        assertEquals(Integer.valueOf(42),
                StringToObjectConverter.convertArg(ca, " 42 ", Integer.TYPE));
        assertEquals(Long.valueOf(123L),
                StringToObjectConverter.convertArg(ca, "123", Long.TYPE));
        assertEquals(Float.valueOf(3.14f),
                StringToObjectConverter.convertArg(ca, "3.14", Float.TYPE));
        assertEquals(Double.valueOf(2.718),
                StringToObjectConverter.convertArg(ca, "2.718", Double.TYPE));
        assertEquals(Boolean.TRUE,
                StringToObjectConverter.convertArg(ca, "TrUe", Boolean.TYPE));
        assertEquals(Boolean.FALSE,
                StringToObjectConverter.convertArg(ca, "false", Boolean.TYPE));
    }

    @Test
    public void testConvertArg_BooleanInvalidReturnsNull() {
        TestContextAware ca = new TestContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, "yes", Boolean.TYPE));
    }

    @Test
    public void testConvertArg_EnumConversion() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "ONE", TestEnum.class);
        assertEquals(TestEnum.ONE, result);
    }

    @Test
    public void testConvertArg_ValueOfMethodConversion() {
        TestContextAware ca = new TestContextAware();
        // Integer.valueOf(String) returns an Integer
        Object result = StringToObjectConverter.convertArg(ca, "7", Integer.class);
        assertEquals(Integer.valueOf(7), result);
    }

    @Test
    public void testConvertArg_CharsetStandardName() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), result);
    }

    @Test
    public void testConvertArg_CharsetNullStringReturnsDefault() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, CoreConstants.NULL_STR, Charset.class);
        assertEquals(Charset.defaultCharset(), result);
        assertTrue(ca.getInfo().contains("Converting the string \"null\" as Charset.defaultCharset()"));
    }

    @Test
    public void testConvertArg_UnsupportedCharsetReturnsNullAndLogsError() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UNSUPPORTED_CHARSET", Charset.class);
        assertNull(result);
        assertTrue(ca.getError().contains("Failed to get charset [UNSUPPORTED_CHARSET]"));
    }

    @Test
    public void testConvertArg_UnhandledTypeReturnsNull() {
        TestContextAware ca = new TestContextAware();
        // java.util.Date does not match any conversion branch
        Object result = StringToObjectConverter.convertArg(ca, "2021-01-01", java.util.Date.class);
        assertNull(result);
    }

    @Test
    public void testGetValueOfMethod_ExistingMethod() throws Exception {
        Method m = StringToObjectConverter.getValueOfMethod(Integer.class);
        assertNotNull(m);
        assertEquals("valueOf", m.getName());
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
        assertArrayEquals(new Class[]{String.class}, m.getParameterTypes());
    }

    @Test
    public void testGetValueOfMethod_NoMethodReturnsNull() {
        Method m = StringToObjectConverter.getValueOfMethod(NoValueOf.class);
        assertNull(m);
    }

    @Test
    public void testFollowsTheValueOfConvention_True() {
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(Integer.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_False() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(NoValueOf.class));
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(String.class));
    }

    /* ---------------------------------------------------------------------- */
    /*                     EDGE CASES & EXCEPTION SCENARIOS                  */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConvertArg_NullContextAware() {
        // The method does not guard against a null ContextAware – it will
        // throw a NPE when trying to call ca.addInfo / ca.addError.
        StringToObjectConverter.convertArg(null, "UTF-8", Charset.class);
    }

    @Test
    public void testConvertArg_EmptyStringForPrimitiveNumber() {
        TestContextAware ca = new TestContextAware();
        // Number parsing of an empty string throws NumberFormatException,
        // which propagates as a RuntimeException from Integer.valueOf etc.
        // The method does not catch it, so we expect the exception.
        try {
            StringToObjectConverter.convertArg(ca, "   ", Integer.TYPE);
            fail("Expected NumberFormatException");
        } catch (NumberFormatException e) {
            // expected
        }
    }

    @Test
    public void testConvertArg_EnumCaseSensitivity() {
        TestContextAware ca = new TestContextAware();
        // Enum.valueOf is case‑sensitive
        assertNull(StringToObjectConverter.convertArg(ca, "one", TestEnum.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_EnumWithValueOfMethod() {
        // Enums also have a static valueOf(String) method, but the method
        // should already return true because of the enum check.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(TestEnum.class));
    }

    @Test
    public void testConvertArg_ValueOfMethodThrowsException() {
        TestContextAware ca = new TestContextAware() {
            @Override public void addError(String msg, Throwable ex) {
                super.addError(msg, ex);
                // capture the exception message for verification
                addError(msg);
            }
        };
        // Integer.valueOf will throw NumberFormatException for non‑numeric input
        Object result = StringToObjectConverter.convertArg(ca, "notANumber", Integer.class);
        assertNull(result);
        assertTrue(ca.getError().contains("Failed to invoke"));
    }
}
