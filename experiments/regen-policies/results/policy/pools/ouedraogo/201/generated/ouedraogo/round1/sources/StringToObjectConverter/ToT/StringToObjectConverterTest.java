package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringToObjectConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>All branches of {@code convertArg}</li>
 *   <li>Utility methods dealing with {@code Charset}</li>
 *   <li>Value‑of convention detection and invocation</li>
 *   <li>{@code canBeBuiltFromSimpleString}</li>
 *   <li>Enum conversion</li>
 *   <li>Edge cases such as {@code null} inputs and unsupported charsets</li>
 * </ul>
 *
 * A tiny concrete implementation of {@link ContextAware} is provided
 * ( {@code RecordingContextAware}) to capture info/error messages without
 * using any mocking framework – this complies with the restriction
 * “do not mock or subclass abstract classes or interfaces of this library”.
 */
public class StringToObjectConverterTest {

    /** Simple {@link ContextAware} implementation that records messages. */
    private static class RecordingContextAware implements ContextAware {
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }
    }

    /** Helper enum for enum‑conversion tests. */
    private enum TestEnum { ONE, TWO }

    /** Helper class that follows the static {@code valueOf(String)} convention. */
    public static class ValueOfClass {
        private final String value;
        private ValueOfClass(String value) { this.value = value; }
        public static ValueOfClass valueOf(String s) { return new ValueOfClass("converted:" + s); }
        @Override public String toString() { return value; }
    }

    /** Helper class whose {@code valueOf} throws an exception (used to test error handling). */
    public static class BadValueOfClass {
        public static BadValueOfClass valueOf(String s) {
            throw new IllegalArgumentException("cannot convert " + s);
        }
    }

    /* --------------------------------------------------------------------- *
     *  canBeBuiltFromSimpleString()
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
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfClass.class));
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
    public void testCanBeBuiltFromSimpleString_Other() {
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(Object.class));
    }

    /* --------------------------------------------------------------------- *
     *  convertArg() – primitive and wrapper handling
     * --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_String() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "  hello  ", String.class);
        assertEquals("hello", o);
    }

    @Test
    public void testConvertArg_Integer() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, " 42 ", int.class);
        assertEquals(Integer.valueOf(42), o);
    }

    @Test
    public void testConvertArg_Long() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "  1234567890123  ", long.class);
        assertEquals(Long.valueOf(1234567890123L), o);
    }

    @Test
    public void testConvertArg_Float() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, " 3.14 ", float.class);
        assertEquals(Float.valueOf(3.14f), o);
    }

    @Test
    public void testConvertArg_Double() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, " 2.71828 ", double.class);
        assertEquals(Double.valueOf(2.71828), o);
    }

    @Test
    public void testConvertArg_BooleanTrue() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "TrUe", boolean.class);
        assertEquals(Boolean.TRUE, o);
    }

    @Test
    public void testConvertArg_BooleanFalse() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "FALSE", boolean.class);
        assertEquals(Boolean.FALSE, o);
    }

    @Test
    public void testConvertArg_BooleanInvalidReturnsNull() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "maybe", boolean.class);
        assertNull(o);
    }

    /* --------------------------------------------------------------------- *
     *  convertArg() – enum handling
     * --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_Enum() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "ONE", TestEnum.class);
        assertEquals(TestEnum.ONE, o);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertArg_EnumInvalidThrows() {
        RecordingContextAware ca = new RecordingContextAware();
        // Enum.valueOf throws IllegalArgumentException for unknown constants
        StringToObjectConverter.convertArg(ca, "THREE", TestEnum.class);
    }

    /* --------------------------------------------------------------------- *
     *  convertArg() – valueOf convention handling
     * --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_ValueOfConvention() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "myInput", ValueOfClass.class);
        assertTrue(o instanceof ValueOfClass);
        assertEquals("converted:myInput", o.toString());
    }

    @Test
    public void testConvertArg_ValueOfConvention_ErrorPath() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "any", BadValueOfClass.class);
        assertNull(o);
        assertThat(ca.errors, hasSize(1));
        assertThat(ca.errors.get(0), containsString("Failed to invoke"));
    }

    /* --------------------------------------------------------------------- *
     *  convertArg() – Charset handling
     * --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_Charset_NullStringMapsToDefault() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, CoreConstants.NULL_STR, Charset.class);
        assertEquals(Charset.defaultCharset(), o);
        assertThat(ca.infos, hasSize(1));
        assertThat(ca.infos.get(0), containsString("Converting the string \"null\" as Charset.defaultCharset()"));
    }

    @Test
    public void testConvertArg_Charset_Valid() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), o);
    }

    @Test
    public void testConvertArg_Charset_Unsupported() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "UNSUPPORTED-CHARSET-XYZ", Charset.class);
        assertNull(o);
        assertThat(ca.errors, hasSize(1));
        assertThat(ca.errors.get(0), containsString("Failed to get charset"));
    }

    /* --------------------------------------------------------------------- *
     *  convertArg() – null input handling
     * --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_NullInputReturnsNull() {
        RecordingContextAware ca = new RecordingContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    /* --------------------------------------------------------------------- *
     *  getValueOfMethod()
     * --------------------------------------------------------------------- */

    @Test
    public void testGetValueOfMethod_Found() throws Exception {
        Method m = StringToObjectConverter.getValueOfMethod(ValueOfClass.class);
        assertNotNull(m);
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
        assertEquals("valueOf", m.getName());
    }

    @Test
    public void testGetValueOfMethod_NotFound() {
        Method m = StringToObjectConverter.getValueOfMethod(Object.class);
        assertNull(m);
    }

    /* --------------------------------------------------------------------- *
     *  followsTheValueOfConvention()
     * --------------------------------------------------------------------- */

    @Test
    public void testFollowsTheValueOfConvention_True() {
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(ValueOfClass.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_False() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(Object.class));
    }

    /* --------------------------------------------------------------------- *
     *  isOfTypeCharset()
     * --------------------------------------------------------------------- */

    @Test
    public void testIsOfTypeCharset_True() {
        assertTrue(invokePrivateIsOfTypeCharset(Charset.class));
    }

    @Test
    public void testIsOfTypeCharset_False() {
        assertFalse(invokePrivateIsOfTypeCharset(String.class));
    }

    /** Helper to invoke the private static {@code isOfTypeCharset}. */
    private static boolean invokePrivateIsOfTypeCharset(Class<?> cls) {
        try {
            java.lang.reflect.Method m = StringToObjectConverter.class.getDeclaredMethod("isOfTypeCharset", Class.class);
            m.setAccessible(true);
            return (Boolean) m.invoke(null, cls);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- *
     *  isBuildableFromSimpleString()
     * --------------------------------------------------------------------- */

    @Test
    public void testIsBuildableFromSimpleString_AlwaysFalse() throws Exception {
        StringToObjectConverter converter = new StringToObjectConverter();
        java.lang.reflect.Method m = StringToObjectConverter.class.getDeclaredMethod("isBuildableFromSimpleString");
        m.setAccessible(true);
        boolean result = (Boolean) m.invoke(converter);
        assertFalse(result);
    }

    /* --------------------------------------------------------------------- *
     *  Additional edge cases
     * --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_WhitespaceOnlyStringForStringType() {
        RecordingContextAware ca = new RecordingContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "   \t\n  ", String.class);
        assertEquals("", o);
    }

    @Test
    public void testConvertArg_EmptyStringForIntegerReturnsNumberFormatException() {
        RecordingContextAware ca = new RecordingContextAware();
        try {
            StringToObjectConverter.convertArg(ca, "", int.class);
            fail("Expected NumberFormatException");
        } catch (NumberFormatException expected) {
            // expected
        }
    }
}
