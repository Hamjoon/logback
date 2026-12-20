package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StringToObjectConverterTest {

    /** Simple stub implementation of {@link ContextAware} that records messages. */
    private static class TestContextAware implements ContextAware {
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " " + ex); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " " + ex); }
    }

    /** Sample enum used for enum‑conversion tests. */
    private enum SampleEnum { ONE, TWO, THREE }

    /** Class that follows the static {@code valueOf(String)} convention. */
    public static class WithStaticValueOf {
        public static String valueOf(String s) {
            return "static:" + s;
        }
    }

    /** Class that has a non‑static {@code valueOf(String)} method – should not be recognised as following the convention. */
    public static class WithInstanceValueOf {
        public String valueOf(String s) {
            return "instance:" + s;
        }
    }

    /** Class without any {@code valueOf(String)} method. */
    public static class NoValueOf { }

    /* --------------------------------------------------------------------- */
    /*                     canBeBuiltFromSimpleString() tests               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCanBeBuiltFromSimpleString_Primitive() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_JavaLang() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Boolean.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_ValueOfConvention() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(WithStaticValueOf.class));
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
    public void testCanBeBuiltFromSimpleString_Negative() {
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(java.util.Date.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(WithInstanceValueOf.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(NoValueOf.class));
    }

    /* --------------------------------------------------------------------- */
    /*                     getValueOfMethod() / followsTheValueOfConvention() tests */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValueOfMethod_Found() throws Exception {
        Method m = StringToObjectConverter.getValueOfMethod(WithStaticValueOf.class);
        assertNotNull(m);
        assertEquals("valueOf", m.getName());
        assertTrue(m.getParameterTypes().length == 1);
        assertEquals(String.class, m.getParameterTypes()[0]);
    }

    @Test
    public void testGetValueOfMethod_NotFound() {
        assertNull(StringToObjectConverter.getValueOfMethod(NoValueOf.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_Static() {
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(WithStaticValueOf.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_Instance() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(WithInstanceValueOf.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_None() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(NoValueOf.class));
    }

    /* --------------------------------------------------------------------- */
    /*                     convertArg() tests                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_NullValue() {
        TestContextAware ca = new TestContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    @Test
    public void testConvertArg_StringTrim() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "  hello world  ", String.class);
        assertEquals("hello world", result);
    }

    @Test
    public void testConvertArg_PrimitiveTypes() {
        TestContextAware ca = new TestContextAware();

        assertEquals(Integer.valueOf(42), StringToObjectConverter.convertArg(ca, " 42 ", int.class));
        assertEquals(Long.valueOf(1234567890123L), StringToObjectConverter.convertArg(ca, "1234567890123", long.class));
        assertEquals(Float.valueOf(3.14f), StringToObjectConverter.convertArg(ca, "3.14", float.class));
        assertEquals(Double.valueOf(2.71828), StringToObjectConverter.convertArg(ca, " 2.71828 ", double.class));

        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "TRUE", boolean.class));
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "false", boolean.class));
        // unrecognised boolean string -> null
        assertNull(StringToObjectConverter.convertArg(ca, "yes", boolean.class));
    }

    @Test
    public void testConvertArg_EnumConversion() {
        TestContextAware ca = new TestContextAware();

        Object result = StringToObjectConverter.convertArg(ca, "TWO", SampleEnum.class);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.TWO, result);
    }

    @Test
    public void testConvertArg_EnumConversionInvalid() {
        TestContextAware ca = new TestContextAware();
        try {
            StringToObjectConverter.convertArg(ca, "FOUR", SampleEnum.class);
            fail("Expected IllegalArgumentException for invalid enum constant");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testConvertArg_ValueOfConversion() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "myvalue", WithStaticValueOf.class);
        assertEquals("static:myvalue", result);
    }

    @Test
    public void testConvertArg_ValueOfConversionFailsGracefully() {
        TestContextAware ca = new TestContextAware();
        // WithInstanceValueOf has a valueOf method but it is NOT static, therefore
        // StringToObjectConverter will not attempt conversion via valueOf.
        Object result = StringToObjectConverter.convertArg(ca, "anything", WithInstanceValueOf.class);
        assertNull(result);
        // No error should be logged because conversion path is simply not taken.
        assertTrue(ca.errors.isEmpty());
    }

    @Test
    public void testConvertArg_Charset_Normal() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertTrue(result instanceof Charset);
        assertEquals("UTF-8", ((Charset) result).name());
        assertTrue(ca.errors.isEmpty());
    }

    @Test
    public void testConvertArg_Charset_NullStringKeyword() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, CoreConstants.NULL_STR, Charset.class);
        assertNotNull(result);
        assertEquals(Charset.defaultCharset(), result);
        // Verify that an informational message was recorded
        assertFalse(ca.infos.isEmpty());
        assertTrue(ca.infos.get(0).contains("Converting the string \"null\" as Charset.defaultCharset()"));
    }

    @Test
    public void testConvertArg_Charset_Unsupported() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "unsupported-charset-xyz", Charset.class);
        assertNull(result);
        assertFalse(ca.errors.isEmpty());
        assertTrue(ca.errors.get(0).contains("Failed to get charset [unsupported-charset-xyz]"));
    }

    /* --------------------------------------------------------------------- */
    /*                     isBuildableFromSimpleString() test               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsBuildableFromSimpleString_ReturnsFalse() throws Exception {
        StringToObjectConverter converter = new StringToObjectConverter();
        // The method is package‑private, but we can access it via reflection.
        Method m = StringToObjectConverter.class.getDeclaredMethod("isBuildableFromSimpleString");
        m.setAccessible(true);
        Object result = m.invoke(converter);
        assertEquals(Boolean.FALSE, result);
    }
}
