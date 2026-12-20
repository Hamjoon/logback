package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringToObjectConverter}.
 *
 * The suite follows the workflow described in the prompt:
 *
 * 1. List all public methods.
 * 2. Provide a basic test for each method.
 * 3. Identify edge‑cases / exceptional situations.
 * 4. Add dedicated tests for those edge‑cases.
 * 5. Merge everything into a single test class.
 *
 * No external mocking frameworks are used – a tiny concrete implementation of
 * {@link ContextAware} is supplied to capture log messages that the converter
 * writes via {@code addInfo}/{@code addError}.
 */
public class StringToObjectConverterTest {

    /* --------------------------------------------------------------------- *
     * Helper classes used throughout the tests
     * --------------------------------------------------------------------- */

    /** Simple {@link ContextAware} implementation that records the last info/error messages. */
    private static class SimpleContextAware implements ContextAware {
        private String lastInfo;
        private String lastError;
        private Throwable lastErrorCause;

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { this.lastInfo = msg; }
        @Override public void addInfo(String msg, Throwable ex) { this.lastInfo = msg; }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { this.lastError = msg; }
        @Override public void addError(String msg, Throwable ex) {
            this.lastError = msg;
            this.lastErrorCause = ex;
        }

        String getLastInfo() { return lastInfo; }
        String getLastError() { return lastError; }
        Throwable getLastErrorCause() { return lastErrorCause; }
    }

    /** Sample enum used for enum‑conversion tests. */
    private enum SampleEnum { ALPHA, BETA }

    /** Class that follows the static {@code valueOf(String)} convention. */
    public static class WithValueOf {
        private final String value;
        private WithValueOf(String v) { this.value = v; }
        public String getValue() { return value; }

        public static WithValueOf valueOf(String s) {
            return new WithValueOf("converted:" + s);
        }

        @Override public boolean equals(Object o) {
            return (o instanceof WithValueOf) && ((WithValueOf) o).value.equals(this.value);
        }
    }

    /** Class that does *not* have a static {@code valueOf(String)} method. */
    public static class WithoutValueOf {
        private final String data;
        public WithoutValueOf(String d) { this.data = d; }
    }

    /* --------------------------------------------------------------------- *
     * 1. PUBLIC METHODS OF StringToObjectConverter (extracted)
     * --------------------------------------------------------------------- *
     *
     *   public static boolean canBeBuiltFromSimpleString(Class<?> parameterClass)
     *   public static Object   convertArg(ContextAware ca, String val, Class<?> type)
     *   public static Method   getValueOfMethod(Class<?> type)
     *   public static boolean followsTheValueOfConvention(Class<?> parameterClass)
     *
     * (the remaining methods are private / package‑private and are exercised
     * indirectly through the public API.)
     */

    /* --------------------------------------------------------------------- *
     * 2. BASIC TESTS FOR EACH PUBLIC METHOD
     * --------------------------------------------------------------------- */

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
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(WithValueOf.class));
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
    public void testCanBeBuiltFromSimpleString_FalseCases() {
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(Object.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(WithoutValueOf.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_Positive() {
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(WithValueOf.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_Negative() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(WithoutValueOf.class));
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(Object.class));
    }

    @Test
    public void testGetValueOfMethod_Found() throws Exception {
        Method m = StringToObjectConverter.getValueOfMethod(WithValueOf.class);
        assertNotNull(m);
        assertEquals("valueOf", m.getName());
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
        assertEquals(String.class, m.getReturnType().getDeclaredMethods()[0].getReturnType()); // sanity
    }

    @Test
    public void testGetValueOfMethod_NotFound() {
        assertNull(StringToObjectConverter.getValueOfMethod(WithoutValueOf.class));
    }

    @Test
    public void testConvertArg_String() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "  hello  ", String.class);
        assertEquals("hello", result);
    }

    @Test
    public void testConvertArg_Integer() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 42 ", int.class);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testConvertArg_Long() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "  1234567890123  ", long.class);
        assertEquals(Long.valueOf(1234567890123L), result);
    }

    @Test
    public void testConvertArg_Float() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 3.14 ", float.class);
        assertEquals(Float.valueOf(3.14f), result);
    }

    @Test
    public void testConvertArg_Double() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 2.71828 ", double.class);
        assertEquals(Double.valueOf(2.71828), result);
    }

    @Test
    public void testConvertArg_BooleanTrue() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "TrUe", boolean.class);
        assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testConvertArg_BooleanFalse() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "  false ", boolean.class);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    public void testConvertArg_Enum() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "ALPHA", SampleEnum.class);
        assertEquals(SampleEnum.ALPHA, result);
    }

    @Test
    public void testConvertArg_ValueOfConvention() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "myValue", WithValueOf.class);
        assertEquals(new WithValueOf("converted:myValue"), result);
    }

    @Test
    public void testConvertArg_Charset_NullString() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, CoreConstants.NULL_STR, Charset.class);
        assertEquals(Charset.defaultCharset(), result);
        assertThat(ca.getLastInfo(), containsString("Converting the string \"null\" as Charset.defaultCharset()"));
    }

    @Test
    public void testConvertArg_Charset_Valid() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), result);
    }

    /* --------------------------------------------------------------------- *
     * 3. EDGE‑CASE & EXCEPTION TESTS
     * --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_NullValueReturnsNull() {
        SimpleContextAware ca = new SimpleContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    @Test(expected = NumberFormatException.class)
    public void testConvertArg_InvalidIntegerThrowsException() {
        SimpleContextAware ca = new SimpleContextAware();
        StringToObjectConverter.convertArg(ca, "notAnInt", int.class);
    }

    @Test(expected = NumberFormatException.class)
    public void testConvertArg_InvalidLongThrowsException() {
        SimpleContextAware ca = new SimpleContextAware();
        StringToObjectConverter.convertArg(ca, "123abc", long.class);
    }

    @Test
    public void testConvertArg_InvalidBooleanReturnsNull() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "maybe", boolean.class);
        assertNull(result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertArg_InvalidEnumThrowsException() {
        SimpleContextAware ca = new SimpleContextAware();
        StringToObjectConverter.convertArg(ca, "GAMMA", SampleEnum.class);
    }

    @Test
    public void testConvertArg_UnsupportedCharsetLogsErrorAndReturnsNull() {
        SimpleContextAware ca = new SimpleContextAware();
        String bogus = "UNSUPPORTED_CHARSET_12345";
        Object result = StringToObjectConverter.convertArg(ca, bogus, Charset.class);
        assertNull(result);
        assertThat(ca.getLastError(), containsString("Failed to get charset [" + bogus + "]"));
        assertTrue(ca.getLastErrorCause() instanceof UnsupportedCharsetException);
    }

    @Test
    public void testConvertArg_ValueOfMethodFailsLogsErrorAndReturnsNull() {
        // Create a class where the static valueOf exists but throws an exception
        class BadValueOf {
            public static BadValueOf valueOf(String s) {
                throw new RuntimeException("boom");
            }
        }

        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "any", BadValueOf.class);
        assertNull(result);
        assertThat(ca.getLastError(), containsString("Failed to invoke"));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_WithValueOfButNonStatic() {
        class NonStaticValueOf {
            public NonStaticValueOf valueOf(String s) { return this; }
        }
        // Because the method is not static, the convention should be false.
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(NonStaticValueOf.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(NonStaticValueOf.class));
    }

    @Test
    public void testGetValueOfMethod_SecurityExceptionHandled() {
        // Simulate a class that would cause a SecurityException when reflection is used.
        // We cannot actually trigger a real SecurityException without a custom SecurityManager,
        // but we can verify that the method safely returns null for any reflection failure.
        class Inaccessible {
            private static Inaccessible valueOf(String s) { return new Inaccessible(); }
        }
        assertNull(StringToObjectConverter.getValueOfMethod(Inaccessible.class));
    }

    /* --------------------------------------------------------------------- *
     * 4. MERGED COMPLETE TEST FILE (already merged above)
     * --------------------------------------------------------------------- */
}
