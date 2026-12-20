package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;

/**
 * Comprehensive JUnit4 tests for {@link StringToObjectConverter}.
 */
public class StringToObjectConverterTest {

    /** A simple enum used for conversion tests. */
    private enum TestEnum {
        FOO, BAR
    }

    /** A class that follows the “valueOf(String)” convention. */
    public static class ValueOfExample {
        private final String value;

        private ValueOfExample(String value) {
            this.value = value;
        }

        public static ValueOfExample valueOf(String s) {
            return new ValueOfExample(s);
        }

        public String getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ValueOfExample)) return false;
            return value.equals(((ValueOfExample) o).value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    private ContextAware mockContextAware;

    @Before
    public void setUp() {
        mockContextAware = Mockito.mock(ContextAware.class);
    }

    /* -------------------------------------------------------
     *  Tests for canBeBuiltFromSimpleString(Class<?>)
     * ------------------------------------------------------- */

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
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfExample.class));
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

    /* -------------------------------------------------------
     *  Tests for convertArg(ContextAware, String, Class<?>)
     * ------------------------------------------------------- */

    @Test
    public void testConvertArg_NullValue() {
        assertNull(StringToObjectConverter.convertArg(mockContextAware, null, String.class));
    }

    @Test
    public void testConvertArg_TrimWhitespace() {
        Object result = StringToObjectConverter.convertArg(mockContextAware, "  hello  ", String.class);
        assertEquals("hello", result);
    }

    @Test
    public void testConvertArg_String() {
        assertEquals("test", StringToObjectConverter.convertArg(mockContextAware, "test", String.class));
    }

    @Test
    public void testConvertArg_PrimitiveInt() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, " 42 ", int.class);
        assertTrue(o instanceof Integer);
        assertEquals(42, o);
    }

    @Test
    public void testConvertArg_PrimitiveLong() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, " 1234567890123 ", long.class);
        assertTrue(o instanceof Long);
        assertEquals(1234567890123L, o);
    }

    @Test
    public void testConvertArg_PrimitiveFloat() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, " 3.14 ", float.class);
        assertTrue(o instanceof Float);
        assertEquals(3.14f, (Float) o, 0.00001f);
    }

    @Test
    public void testConvertArg_PrimitiveDouble() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, " 2.71828 ", double.class);
        assertTrue(o instanceof Double);
        assertEquals(2.71828, (Double) o, 0.0000001);
    }

    @Test
    public void testConvertArg_PrimitiveBoolean_True() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, " TrUe ", boolean.class);
        assertSame(Boolean.TRUE, o);
    }

    @Test
    public void testConvertArg_PrimitiveBoolean_False() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, " FaLsE ", boolean.class);
        assertSame(Boolean.FALSE, o);
    }

    @Test
    public void testConvertArg_PrimitiveBoolean_Invalid() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, " maybe ", boolean.class);
        assertNull(o);
    }

    @Test
    public void testConvertArg_Enum() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, "FOO", TestEnum.class);
        assertEquals(TestEnum.FOO, o);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertArg_Enum_InvalidValue() {
        // Enum.valueOf throws IllegalArgumentException for unknown constants
        StringToObjectConverter.convertArg(mockContextAware, "UNKNOWN", TestEnum.class);
    }

    @Test
    public void testConvertArg_ValueOfConvention() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, "myValue", ValueOfExample.class);
        assertTrue(o instanceof ValueOfExample);
        assertEquals(new ValueOfExample("myValue"), o);
    }

    @Test
    public void testConvertArg_ValueOfConvention_MethodThrows() {
        // Create a class whose valueOf throws a RuntimeException
        class BadValueOf {
            public static BadValueOf valueOf(String s) {
                throw new RuntimeException("boom");
            }
        }
        Object o = StringToObjectConverter.convertArg(mockContextAware, "anything", BadValueOf.class);
        assertNull(o);
        Mockito.verify(mockContextAware).addError(Mockito.matches("Failed to invoke .*valueOf.*"), Mockito.any(Throwable.class));
    }

    @Test
    public void testConvertArg_Charset_Valid() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, "UTF-8", Charset.class);
        assertTrue(o instanceof Charset);
        assertEquals(Charset.forName("UTF-8"), o);
    }

    @Test
    public void testConvertArg_Charset_Invalid() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, "THIS_CHARSET_DOES_NOT_EXIST", Charset.class);
        assertNull(o);
        Mockito.verify(mockContextAware).addError(Mockito.matches("Failed to get charset \\[THIS_CHARSET_DOES_NOT_EXIST\\]"), Mockito.any(UnsupportedCharsetException.class));
    }

    @Test
    public void testConvertArg_UnsupportedTypeReturnsNull() {
        Object o = StringToObjectConverter.convertArg(mockContextAware, "some", Object.class);
        assertNull(o);
    }

    /* -------------------------------------------------------
     *  Tests for getValueOfMethod(Class<?>)
     * ------------------------------------------------------- */

    @Test
    public void testGetValueOfMethod_Found() throws Exception {
        Method m = StringToObjectConverter.getValueOfMethod(ValueOfExample.class);
        assertNotNull(m);
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
        assertEquals("valueOf", m.getName());
        assertArrayEquals(new Class[] { String.class }, m.getParameterTypes());
    }

    @Test
    public void testGetValueOfMethod_NotFound() {
        Method m = StringToObjectConverter.getValueOfMethod(String.class);
        assertNull(m);
    }

    /* -------------------------------------------------------
     *  Tests for followsTheValueOfConvention(Class<?>)
     * ------------------------------------------------------- */

    @Test
    public void testFollowsTheValueOfConvention_True() throws Exception {
        // Use reflection to invoke the private static method
        Method privateMethod = StringToObjectConverter.class
                .getDeclaredMethod("followsTheValueOfConvention", Class.class);
        privateMethod.setAccessible(true);
        Boolean result = (Boolean) privateMethod.invoke(null, ValueOfExample.class);
        assertTrue(result);
    }

    @Test
    public void testFollowsTheValueOfConvention_False() throws Exception {
        Method privateMethod = StringToObjectConverter.class
                .getDeclaredMethod("followsTheValueOfConvention", Class.class);
        privateMethod.setAccessible(true);
        Boolean result = (Boolean) privateMethod.invoke(null, String.class);
        assertFalse(result);
    }

    /* -------------------------------------------------------
     *  Tests for isOfTypeCharset(Class<?>)
     * ------------------------------------------------------- */

    @Test
    public void testIsOfTypeCharset_True() throws Exception {
        Method privateMethod = StringToObjectConverter.class
                .getDeclaredMethod("isOfTypeCharset", Class.class);
        privateMethod.setAccessible(true);
        Boolean result = (Boolean) privateMethod.invoke(null, Charset.class);
        assertTrue(result);
    }

    @Test
    public void testIsOfTypeCharset_False() throws Exception {
        Method privateMethod = StringToObjectConverter.class
                .getDeclaredMethod("isOfTypeCharset", Class.class);
        privateMethod.setAccessible(true);
        Boolean result = (Boolean) privateMethod.invoke(null, String.class);
        assertFalse(result);
    }

    /* -------------------------------------------------------
     *  Tests for the instance method isBuildableFromSimpleString()
     * ------------------------------------------------------- */

    @Test
    public void testIsBuildableFromSimpleString_InstanceMethod() {
        StringToObjectConverter converter = new StringToObjectConverter();
        // The method is package‑private; we can call it directly because the test class is in the same package.
        assertFalse(converter.isBuildableFromSimpleString());
    }
}
