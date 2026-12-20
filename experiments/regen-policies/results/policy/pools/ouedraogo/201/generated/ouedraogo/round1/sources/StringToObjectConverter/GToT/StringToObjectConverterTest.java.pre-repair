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

    /** -----------------------------------------------------------------------
     *  Helper implementation of ContextAware used in the tests.
     *  --------------------------------------------------------------------- */
    private static class TestContextAware implements ContextAware {

        private final List<String> infos = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override
        public void setContext(Context context) {
            // no‑op for tests
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for tests
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " : " + ex.getMessage());
        }

        @Override
        public void addWarn(String msg) {
            // not needed for current tests
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // not needed for current tests
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getMessage());
        }

        List<String> getInfos() {
            return infos;
        }

        List<String> getErrors() {
            return errors;
        }
    }

    /** -----------------------------------------------------------------------
     *  Sample enum used for enum‑conversion tests.
     *  --------------------------------------------------------------------- */
    private enum SampleEnum {
        ONE, TWO, THREE
    }

    /** -----------------------------------------------------------------------
     *  Class that follows the valueOf convention (static valueOf(String)).
     *  --------------------------------------------------------------------- */
    public static class ValueOfClass {
        private final String value;

        private ValueOfClass(String value) {
            this.value = value;
        }

        public static ValueOfClass valueOf(String s) {
            return new ValueOfClass("converted:" + s);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ValueOfClass)) return false;
            ValueOfClass that = (ValueOfClass) o;
            return value.equals(that.value);
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /** -----------------------------------------------------------------------
     *  Class that defines a *non‑static* valueOf(String) method – should NOT be
     *  considered as following the convention.
     *  --------------------------------------------------------------------- */
    public static class NonStaticValueOf {
        public NonStaticValueOf valueOf(String s) {
            return new NonStaticValueOf();
        }
    }

    /** -----------------------------------------------------------------------
     *  1. Tests for canBeBuiltFromSimpleString(...)
     *  --------------------------------------------------------------------- */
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
    public void testCanBeBuiltFromSimpleString_OtherClass() {
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(Object.class));
    }

    /** -----------------------------------------------------------------------
     *  2. Tests for getValueOfMethod(...)
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetValueOfMethod_Found() throws Exception {
        Method m = StringToObjectConverter.getValueOfMethod(ValueOfClass.class);
        assertNotNull(m);
        assertEquals(StringToObjectConverter.class.getDeclaredMethod("convertByValueOfMethod",
                ContextAware.class, Class.class, String.class).getParameterTypes().length, 3);
        // verify method name and parameter type
        assertEquals(CoreConstants.VALUE_OF, m.getName());
        assertArrayEquals(new Class[]{String.class}, m.getParameterTypes());
    }

    @Test
    public void testGetValueOfMethod_NotFound() {
        assertNull(StringToObjectConverter.getValueOfMethod(Object.class));
        assertNull(StringToObjectConverter.getValueOfMethod(NonStaticValueOf.class));
    }

    /** -----------------------------------------------------------------------
     *  3. Tests for followsTheValueOfConvention(...)
     *  --------------------------------------------------------------------- */
    @Test
    public void testFollowsTheValueOfConvention_True() {
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(ValueOfClass.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_False_NoMethod() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(Object.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_False_NonStatic() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(NonStaticValueOf.class));
    }

    /** -----------------------------------------------------------------------
     *  4. Tests for convertArg(...)
     *  --------------------------------------------------------------------- */
    @Test
    public void testConvertArg_NullValue() {
        TestContextAware ca = new TestContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    @Test
    public void testConvertArg_StringTrim() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "  hello  ", String.class);
        assertEquals("hello", result);
    }

    @Test
    public void testConvertArg_Integer() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 42 ", Integer.TYPE);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testConvertArg_Long() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 1234567890123 ", Long.TYPE);
        assertEquals(Long.valueOf(1234567890123L), result);
    }

    @Test
    public void testConvertArg_Float() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 3.14 ", Float.TYPE);
        assertEquals(Float.valueOf(3.14f), result);
    }

    @Test
    public void testConvertArg_Double() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 2.71828 ", Double.TYPE);
        assertEquals(Double.valueOf(2.71828), result);
    }

    @Test
    public void testConvertArg_BooleanTrue() {
        TestContextAware ca = new TestContextAware();
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "TrUe", Boolean.TYPE));
    }

    @Test
    public void testConvertArg_BooleanFalse() {
        TestContextAware ca = new TestContextAware();
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "FaLsE", Boolean.TYPE));
    }

    @Test
    public void testConvertArg_BooleanInvalidReturnsNull() {
        TestContextAware ca = new TestContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, "notABoolean", Boolean.TYPE));
    }

    @Test
    public void testConvertArg_EnumConversion() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "TWO", SampleEnum.class);
        assertEquals(SampleEnum.TWO, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertArg_EnumConversionInvalidThrowsException() {
        // Enum.valueOf throws IllegalArgumentException for unknown constants
        TestContextAware ca = new TestContextAware();
        StringToObjectConverter.convertArg(ca, "UNKNOWN", SampleEnum.class);
    }

    @Test
    public void testConvertArg_ValueOfConvention() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "myValue", ValueOfClass.class);
        assertEquals(new ValueOfClass("converted:myValue"), result);
    }

    @Test
    public void testConvertArg_ValueOfInvocationFailureReturnsNullAndLogsError() {
        // Create a class whose static valueOf throws a RuntimeException
        class BadValueOf {
            public static BadValueOf valueOf(String s) {
                throw new RuntimeException("boom");
            }
        }

        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "anything", BadValueOf.class);
        assertNull(result);
        assertEquals(1, ca.getErrors().size());
        assertTrue(ca.getErrors().get(0).contains("Failed to invoke"));
    }

    @Test
    public void testConvertArg_CharsetNullStringReturnsDefault() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, CoreConstants.NULL_STR, Charset.class);
        assertEquals(Charset.defaultCharset(), result);
        assertEquals(1, ca.getInfos().size());
        assertTrue(ca.getInfos().get(0).contains("Converting the string \"null\" as Charset.defaultCharset()"));
    }

    @Test
    public void testConvertArg_CharsetSupported() {
        TestContextAware ca = new TestContextAware();
        Charset utf8 = Charset.forName("UTF-8");
        Object result = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(utf8, result);
        assertTrue(ca.getInfos().isEmpty());
        assertTrue(ca.getErrors().isEmpty());
    }

    @Test
    public void testConvertArg_CharsetUnsupportedReturnsNullAndLogsError() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "no-such-charset", Charset.class);
        assertNull(result);
        assertEquals(1, ca.getErrors().size());
        assertTrue(ca.getErrors().get(0).contains("Failed to get charset"));
    }

    @Test
    public void testConvertArg_UnsupportedTargetTypeReturnsNull() {
        TestContextAware ca = new TestContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "some", Object.class);
        assertNull(result);
    }

    /** -----------------------------------------------------------------------
     *  5. Additional sanity checks for private helpers via public API.
     *  --------------------------------------------------------------------- */
    @Test
    public void testIsOfTypeCharset_ThroughPublicPath() {
        // isOfTypeCharset is private; we verify its effect via convertArg
        TestContextAware ca = new TestContextAware();
        Charset result = (Charset) StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), result);
    }
}
