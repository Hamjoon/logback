package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;
import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class StringToObjectConverterTest {

    /**
     * Simple concrete implementation of {@link ContextAware} used only for
     * capturing messages that the {@code StringToObjectConverter} writes.
     */
    private static class TestContextAware implements ContextAware {
        private String lastInfo;
        private String lastError;

        @Override
        public void setContext(Context context) { /* no‑op */ }

        @Override
        public Context getContext() { return null; }

        @Override
        public void addStatus(Status status) { /* no‑op */ }

        @Override
        public void addInfo(String msg) {
            this.lastInfo = msg;
        }

        @Override
        public void addInfo(String msg, Throwable ex) { /* ignore */ }

        @Override
        public void addWarn(String msg) { /* ignore */ }

        @Override
        public void addWarn(String msg, Throwable ex) { /* ignore */ }

        @Override
        public void addError(String msg) {
            this.lastError = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) { /* ignore */ }

        public String getLastInfo() {
            return lastInfo;
        }

        public String getLastError() {
            return lastError;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper types used by the tests                                         */
    /* --------------------------------------------------------------------- */

    // a class that follows the valueOf convention
    public static class ValueOfClass {
        private final String value;

        private ValueOfClass(String value) {
            this.value = value;
        }

        public static ValueOfClass valueOf(String s) {
            return new ValueOfClass(s);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ValueOfClass)) return false;
            return value.equals(((ValueOfClass) o).value);
        }

        @Override
        public String toString() {
            return "ValueOfClass[" + value + "]";
        }
    }

    // a class that does NOT have a static valueOf(String) method
    public static class NoValueOfClass {
        public NoValueOfClass(String s) { }
    }

    // an enum used for conversion tests
    public enum SampleEnum {
        ONE, TWO, THREE
    }

    /* --------------------------------------------------------------------- */
    /* Tests for canBeBuiltFromSimpleString                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCanBeBuiltFromSimpleString_Primitive() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_JavaLangClasses() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Long.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_ValueOfConvention() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfClass.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(NoValueOfClass.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_EnumAndCharset() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(SampleEnum.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Charset.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_UnrelatedClass() {
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(java.util.Date.class));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getValueOfMethod & followsTheValueOfConvention                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValueOfMethod_Found() throws Exception {
        Method m = StringToObjectConverter.getValueOfMethod(ValueOfClass.class);
        assertNotNull(m);
        assertEquals("valueOf", m.getName());
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
    }

    @Test
    public void testGetValueOfMethod_NotFound() {
        Method m = StringToObjectConverter.getValueOfMethod(NoValueOfClass.class);
        assertNull(m);
    }

    @Test
    public void testFollowsTheValueOfConvention() {
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(ValueOfClass.class));
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(NoValueOfClass.class));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for convertArg                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_NullValue() {
        TestContextAware ca = new TestContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    @Test
    public void testConvertArg_StringTrimming() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "  hello world  ", String.class);
        assertEquals("hello world", result);
    }

    @Test
    public void testConvertArg_PrimitiveNumbers() {
        TestContextAware ca = new TestContextAware();

        assertEquals(42, StringToObjectConverter.convertArg(ca, " 42 ", int.class));
        assertEquals(1234567890123L, StringToObjectConverter.convertArg(ca, "1234567890123", long.class));
        assertEquals(3.14f, (Float) StringToObjectConverter.convertArg(ca, "3.14", float.class), 0.00001);
        assertEquals(2.71828, (Double) StringToObjectConverter.convertArg(ca, "2.71828", double.class), 0.0000001);
    }

    @Test
    public void testConvertArg_BooleanValues() {
        TestContextAware ca = new TestContextAware();

        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "true", boolean.class));
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "FALSE", boolean.class));
        // any other string should result in null (as per implementation)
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
    public void testConvertArg_ValueOfClassConversion() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "myValue", ValueOfClass.class);
        assertTrue(result instanceof ValueOfClass);
        assertEquals(new ValueOfClass("myValue"), result);
    }

    @Test
    public void testConvertArg_ValueOfClassConversion_ErrorPath() {
        // Force an error by passing a null string (valueOf will be invoked with null)
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, null, ValueOfClass.class);
        assertNull(result);
        // The ContextAware should have recorded an error message
        assertNotNull(ca.getLastError());
        assertTrue(ca.getLastError().contains("Failed to invoke"));
    }

    @Test
    public void testConvertArg_CharsetNormal() {
        TestContextAware ca = new TestContextAware();
        Charset cs = (Charset) StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), cs);
    }

    @Test
    public void testConvertArg_CharsetNullString() {
        TestContextAware ca = new TestContextAware();
        Charset cs = (Charset) StringToObjectConverter.convertArg(ca, CoreConstants.NULL_STR, Charset.class);
        assertEquals(Charset.defaultCharset(), cs);
        assertNotNull(ca.getLastInfo());
        assertTrue(ca.getLastInfo().contains("Converting the string \"null\" as Charset.defaultCharset()"));
    }

    @Test
    public void testConvertArg_CharsetUnsupported() {
        TestContextAware ca = new TestContextAware();
        Charset cs = (Charset) StringToObjectConverter.convertArg(ca, "non‑existent‑charset", Charset.class);
        assertNull(cs);
        assertNotNull(ca.getLastError());
        assertTrue(ca.getLastError().contains("Failed to get charset"));
    }

    /* --------------------------------------------------------------------- */
    /* Test for the private isBuildableFromSimpleString method (always false) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsBuildableFromSimpleString_AlwaysFalse() throws Exception {
        StringToObjectConverter converter = new StringToObjectConverter();
        Method m = StringToObjectConverter.class.getDeclaredMethod("isBuildableFromSimpleString");
        m.setAccessible(true);
        Object result = m.invoke(converter);
        assertEquals(Boolean.FALSE, result);
    }

    /* --------------------------------------------------------------------- */
    /* Additional sanity checks                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_UnsupportedTypeReturnsNull() {
        TestContextAware ca = new TestContextAware();
        // java.util.Date does not match any conversion rule
        Object result = StringToObjectConverter.convertArg(ca, "2021-01-01", java.util.Date.class);
        assertNull(result);
    }
}
