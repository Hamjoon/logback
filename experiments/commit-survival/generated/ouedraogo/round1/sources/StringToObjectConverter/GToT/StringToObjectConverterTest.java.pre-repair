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

    /* --------------------------------------------------------------------- */
    /* Helper implementation of ContextAware used by the tests                */
    /* --------------------------------------------------------------------- */
    private static class SimpleContextAware implements ContextAware {
        private final List<String> errorMessages = new ArrayList<>();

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
            errorMessages.add(msg + " : " + ex.getMessage());
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test data types used for the various edge‑case scenarios                */
    /* --------------------------------------------------------------------- */
    private enum SampleEnum { ONE, TWO, THREE }

    /** A class that follows the “valueOf(String)” convention */
    public static class ValueOfClass {
        private final String value;
        private ValueOfClass(String value) { this.value = value; }
        public static ValueOfClass valueOf(String s) { return new ValueOfClass(s); }
        @Override public boolean equals(Object o) {
            return (o instanceof ValueOfClass) && ((ValueOfClass) o).value.equals(this.value);
        }
    }

    /** A class that has a non‑static valueOf(String) method – should NOT be used */
    public static class NonStaticValueOf {
        public NonStaticValueOf valueOf(String s) { return new NonStaticValueOf(); }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  canBeBuiltFromSimpleString                                            */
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
    }

    @Test
    public void testCanBeBuiltFromSimpleString_ValueOfConvention() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfClass.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(NonStaticValueOf.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_Enum() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(SampleEnum.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_Charset() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Charset.class));
    }

    @Test(expected = NullPointerException.class)
    public void testCanBeBuiltFromSimpleString_Null() {
        StringToObjectConverter.canBeBuiltFromSimpleString(null);
    }

    /* --------------------------------------------------------------------- */
    /* 2.  convertArg                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_NullValueReturnsNull() {
        SimpleContextAware ca = new SimpleContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    @Test
    public void testConvertArg_StringTrim() {
        SimpleContextAware ca = new SimpleContextAware();
        assertEquals("hello", StringToObjectConverter.convertArg(ca, "  hello  ", String.class));
    }

    @Test
    public void testConvertArg_Integer() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 42 ", int.class);
        assertTrue(result instanceof Integer);
        assertEquals(42, result);
    }

    @Test(expected = NumberFormatException.class)
    public void testConvertArg_IntegerInvalidNumber() {
        SimpleContextAware ca = new SimpleContextAware();
        StringToObjectConverter.convertArg(ca, "notANumber", int.class);
    }

    @Test
    public void testConvertArg_Long() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "1234567890123", long.class);
        assertTrue(result instanceof Long);
        assertEquals(1234567890123L, result);
    }

    @Test
    public void testConvertArg_Float() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "3.14", float.class);
        assertTrue(result instanceof Float);
        assertEquals(3.14f, (Float) result, 0.0001);
    }

    @Test
    public void testConvertArg_Double() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "2.71828", double.class);
        assertTrue(result instanceof Double);
        assertEquals(2.71828, (Double) result, 0.000001);
    }

    @Test
    public void testConvertArg_BooleanTrue() {
        SimpleContextAware ca = new SimpleContextAware();
        assertEquals(Boolean.TRUE,
                StringToObjectConverter.convertArg(ca, "TrUe", boolean.class));
    }

    @Test
    public void testConvertArg_BooleanFalse() {
        SimpleContextAware ca = new SimpleContextAware();
        assertEquals(Boolean.FALSE,
                StringToObjectConverter.convertArg(ca, " false ", boolean.class));
    }

    @Test
    public void testConvertArg_BooleanInvalidReturnsNull() {
        SimpleContextAware ca = new SimpleContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, "yes", boolean.class));
    }

    @Test
    public void testConvertArg_EnumConversion() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "TWO", SampleEnum.class);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.TWO, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertArg_EnumInvalidValue() {
        SimpleContextAware ca = new SimpleContextAware();
        StringToObjectConverter.convertArg(ca, "FOUR", SampleEnum.class);
    }

    @Test
    public void testConvertArg_ValueOfConvention() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "myValue", ValueOfClass.class);
        assertTrue(result instanceof ValueOfClass);
        assertEquals(new ValueOfClass("myValue"), result);
    }

    @Test
    public void testConvertArg_ValueOfConvention_NoStaticMethodReturnsNull() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "anything", NonStaticValueOf.class);
        assertNull(result);
        // error message should have been recorded
        assertFalse(ca.getErrorMessages().isEmpty());
    }

    @Test
    public void testConvertArg_CharsetValid() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertTrue(result instanceof Charset);
        assertEquals(Charset.forName("UTF-8"), result);
    }

    @Test
    public void testConvertArg_CharsetUnsupported() {
        SimpleContextAware ca = new SimpleContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "no-such-charset", Charset.class);
        assertNull(result);
        assertFalse(ca.getErrorMessages().isEmpty());
        assertThat(ca.getErrorMessages().get(0), org.hamcrest.Matchers.containsString("Failed to get charset"));
    }

    @Test
    public void testConvertArg_UnsupportedTypeReturnsNull() {
        SimpleContextAware ca = new SimpleContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, "anything", Object.class));
    }

    /* --------------------------------------------------------------------- */
    /* 3.  getValueOfMethod                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValueOfMethod_ExistsAndStatic() throws Exception {
        Method m = StringToObjectConverter.getValueOfMethod(ValueOfClass.class);
        assertNotNull(m);
        assertEquals("valueOf", m.getName());
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
    }

    @Test
    public void testGetValueOfMethod_NonStaticExistsReturnsMethod() throws Exception {
        Method m = StringToObjectConverter.getValueOfMethod(NonStaticValueOf.class);
        assertNotNull(m);
        // The method exists but is not static – callers will later reject it
        assertFalse(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
    }

    @Test
    public void testGetValueOfMethod_NoMethodReturnsNull() {
        Method m = StringToObjectConverter.getValueOfMethod(String.class); // String has no valueOf(String)
        assertNull(m);
    }

    @Test(expected = NullPointerException.class)
    public void testGetValueOfMethod_NullArgument() {
        StringToObjectConverter.getValueOfMethod(null);
    }
}
