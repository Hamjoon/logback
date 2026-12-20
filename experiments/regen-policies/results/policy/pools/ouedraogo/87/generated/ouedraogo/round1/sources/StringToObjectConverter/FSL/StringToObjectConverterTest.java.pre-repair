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

    /** Simple ContextAware implementation that records messages for verification. */
    private static class SimpleContextAware implements ContextAware {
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

    /** Class that follows the static valueOf(String) convention. */
    public static class ValueOfClass {
        private final String value;

        private ValueOfClass(String value) {
            this.value = value;
        }

        public static ValueOfClass valueOf(String s) {
            return new ValueOfClass(s);
        }

        public String getValue() {
            return value;
        }
    }

    /** Enum used for conversion tests. */
    public enum SampleEnum {
        ONE, TWO, THREE
    }

    // ----------------------------------------------------------------------
    // canBeBuiltFromSimpleString
    // ----------------------------------------------------------------------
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
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfClass.class));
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
    public void testCanBeBuiltFromSimpleString_Other() {
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(java.util.Date.class));
    }

    // ----------------------------------------------------------------------
    // followsTheValueOfConvention & getValueOfMethod
    // ----------------------------------------------------------------------
    @Test
    public void testFollowsTheValueOfConvention_Positive() {
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(ValueOfClass.class));
        Method m = StringToObjectConverter.getValueOfMethod(ValueOfClass.class);
        assertNotNull(m);
        assertEquals("valueOf", m.getName());
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
    }

    @Test
    public void testFollowsTheValueOfConvention_Negative() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(String.class));
        assertNull(StringToObjectConverter.getValueOfMethod(String.class));
    }

    // ----------------------------------------------------------------------
    // convertArg – primitive and boxed types
    // ----------------------------------------------------------------------
    @Test
    public void testConvertArg_String() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "  hello  ", String.class);
        assertEquals("hello", o);
    }

    @Test
    public void testConvertArg_Integer() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, " 42 ", int.class);
        assertEquals(Integer.valueOf(42), o);
    }

    @Test
    public void testConvertArg_Long() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, " 1234567890123 ", long.class);
        assertEquals(Long.valueOf(1234567890123L), o);
    }

    @Test
    public void testConvertArg_Float() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, " 3.14 ", float.class);
        assertEquals(Float.valueOf(3.14f), o);
    }

    @Test
    public void testConvertArg_Double() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, " 2.71828 ", double.class);
        assertEquals(Double.valueOf(2.71828), o);
    }

    @Test
    public void testConvertArg_BooleanTrue() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, " TrUe ", boolean.class);
        assertEquals(Boolean.TRUE, o);
    }

    @Test
    public void testConvertArg_BooleanFalse() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, " FaLsE ", boolean.class);
        assertEquals(Boolean.FALSE, o);
    }

    @Test
    public void testConvertArg_BooleanInvalidReturnsNull() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, " maybe ", boolean.class);
        assertNull(o);
    }

    // ----------------------------------------------------------------------
    // convertArg – enum
    // ----------------------------------------------------------------------
    @Test
    public void testConvertArg_Enum() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "TWO", SampleEnum.class);
        assertEquals(SampleEnum.TWO, o);
    }

    // ----------------------------------------------------------------------
    // convertArg – valueOf convention class
    // ----------------------------------------------------------------------
    @Test
    public void testConvertArg_ValueOfClass() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "myValue", ValueOfClass.class);
        assertTrue(o instanceof ValueOfClass);
        assertEquals("myValue", ((ValueOfClass) o).getValue());
    }

    // ----------------------------------------------------------------------
    // convertArg – Charset (normal name)
    // ----------------------------------------------------------------------
    @Test
    public void testConvertArg_Charset_Valid() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), o);
        assertTrue(ca.errors.isEmpty());
    }

    // ----------------------------------------------------------------------
    // convertArg – Charset with special "null" keyword
    // ----------------------------------------------------------------------
    @Test
    public void testConvertArg_Charset_NullKeyword() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, CoreConstants.NULL_STR, Charset.class);
        assertEquals(Charset.defaultCharset(), o);
        assertTrue(ca.infos.stream().anyMatch(msg -> msg.contains("Converting the string \"null\" as Charset.defaultCharset()")));
    }

    // ----------------------------------------------------------------------
    // convertArg – Charset unsupported name
    // ----------------------------------------------------------------------
    @Test
    public void testConvertArg_Charset_Unsupported() {
        SimpleContextAware ca = new SimpleContextAware();
        Object o = StringToObjectConverter.convertArg(ca, "unsupported-charset-xyz", Charset.class);
        assertNull(o);
        assertTrue(ca.errors.stream().anyMatch(msg -> msg.contains("Failed to get charset [unsupported-charset-xyz]")));
    }

    // ----------------------------------------------------------------------
    // convertArg – null input returns null (regardless of target type)
    // ----------------------------------------------------------------------
    @Test
    public void testConvertArg_NullValue() {
        SimpleContextAware ca = new SimpleContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
        assertNull(StringToObjectConverter.convertArg(ca, null, int.class));
        assertNull(StringToObjectConverter.convertArg(ca, null, Charset.class));
    }

    // ----------------------------------------------------------------------
    // isOfTypeCharset – direct test (package‑private static)
    // ----------------------------------------------------------------------
    @Test
    public void testIsOfTypeCharset() throws Exception {
        // Use reflection to access the private static method
        java.lang.reflect.Method m = StringToObjectConverter.class.getDeclaredMethod("isOfTypeCharset", Class.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(null, Charset.class));
        assertFalse((Boolean) m.invoke(null, String.class));
    }
}
