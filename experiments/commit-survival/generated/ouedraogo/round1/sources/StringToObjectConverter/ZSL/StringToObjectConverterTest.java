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
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringToObjectConverter}.
 */
public class StringToObjectConverterTest {

    /** Simple {@link ContextAware} implementation that records error messages. */
    private static class RecordingContextAware implements ContextAware {
        private final List<String> errorMessages = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { errorMessages.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errorMessages.add(msg + " : " + ex); }

        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /** Sample enum used in tests. */
    private enum SampleEnum {
        ONE, TWO
    }

    /** Class that follows the static {@code valueOf(String)} convention. */
    public static class WithValueOf {
        private final String value;

        private WithValueOf(String value) {
            this.value = value;
        }

        public static WithValueOf valueOf(String s) {
            return new WithValueOf(s);
        }

        @Override
        public String toString() {
            return "WithValueOf[" + value + "]";
        }

        public String getValue() {
            return value;
        }
    }

    /** Class without a {@code valueOf(String)} method. */
    public static class WithoutValueOf {
        // No valueOf method
    }

    /* -------------------------------------------------------
     *  Tests for canBeBuiltFromSimpleString()
     * ------------------------------------------------------- */

    @Test
    public void testCanBeBuiltFromSimpleString_Primitive() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_JavaLang() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_NonJavaLang() {
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(java.util.Date.class));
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
    public void testCanBeBuiltFromSimpleString_ValueOfConvention() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(WithValueOf.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(WithoutValueOf.class));
    }

    /* -------------------------------------------------------
     *  Tests for getValueOfMethod()
     * ------------------------------------------------------- */

    @Test
    public void testGetValueOfMethod_Found() throws Exception {
        java.lang.reflect.Method m = StringToObjectConverter.getValueOfMethod(WithValueOf.class);
        assertNotNull(m);
        assertEquals(CoreConstants.VALUE_OF, m.getName());
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
    }

    @Test
    public void testGetValueOfMethod_NotFound() {
        java.lang.reflect.Method m = StringToObjectConverter.getValueOfMethod(WithoutValueOf.class);
        assertNull(m);
    }

    /* -------------------------------------------------------
     *  Tests for convertArg()
     * ------------------------------------------------------- */

    @Test
    public void testConvertArg_NullValue() {
        RecordingContextAware ca = new RecordingContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    @Test
    public void testConvertArg_StringTrimming() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "  hello world  ", String.class);
        assertEquals("hello world", result);
    }

    @Test
    public void testConvertArg_PrimitiveNumbers() {
        RecordingContextAware ca = new RecordingContextAware();

        assertEquals(Integer.valueOf(42),
                StringToObjectConverter.convertArg(ca, " 42 ", int.class));

        assertEquals(Long.valueOf(1234567890123L),
                StringToObjectConverter.convertArg(ca, "1234567890123", long.class));

        assertEquals(Float.valueOf(3.14f),
                StringToObjectConverter.convertArg(ca, "3.14", float.class));

        assertEquals(Double.valueOf(2.71828),
                StringToObjectConverter.convertArg(ca, " 2.71828 ", double.class));
    }

    @Test
    public void testConvertArg_BooleanValues() {
        RecordingContextAware ca = new RecordingContextAware();

        assertEquals(Boolean.TRUE,
                StringToObjectConverter.convertArg(ca, "true", boolean.class));
        assertEquals(Boolean.TRUE,
                StringToObjectConverter.convertArg(ca, "TrUe", boolean.class));

        assertEquals(Boolean.FALSE,
                StringToObjectConverter.convertArg(ca, "false", boolean.class));
        assertEquals(Boolean.FALSE,
                StringToObjectConverter.convertArg(ca, "FaLsE", boolean.class));

        // Invalid boolean string -> null
        assertNull(StringToObjectConverter.convertArg(ca, "yes", boolean.class));
    }

    @Test
    public void testConvertArg_EnumConversion() {
        RecordingContextAware ca = new RecordingContextAware();

        Object result = StringToObjectConverter.convertArg(ca, "ONE", SampleEnum.class);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.ONE, result);
    }

    @Test
    public void testConvertArg_ValueOfClass() {
        RecordingContextAware ca = new RecordingContextAware();

        Object result = StringToObjectConverter.convertArg(ca, "myValue", WithValueOf.class);
        assertTrue(result instanceof WithValueOf);
        assertEquals("myValue", ((WithValueOf) result).getValue());
    }

    @Test
    public void testConvertArg_CharsetValid() {
        RecordingContextAware ca = new RecordingContextAware();

        Object result = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertTrue(result instanceof Charset);
        assertEquals(Charset.forName("UTF-8"), result);
        assertTrue(ca.getErrorMessages().isEmpty());
    }

    @Test
    public void testConvertArg_CharsetInvalid() {
        RecordingContextAware ca = new RecordingContextAware();

        Object result = StringToObjectConverter.convertArg(ca, "THIS_CHARSET_DOES_NOT_EXIST", Charset.class);
        assertNull(result);
        assertThat(ca.getErrorMessages(), hasSize(1));
        assertThat(ca.getErrorMessages().get(0), containsString("THIS_CHARSET_DOES_NOT_EXIST"));
    }

    @Test
    public void testConvertArg_UnsupportedType() {
        RecordingContextAware ca = new RecordingContextAware();

        // java.util.Date does not satisfy any conversion rule
        Object result = StringToObjectConverter.convertArg(ca, "2021-01-01", java.util.Date.class);
        assertNull(result);
    }

    /* -------------------------------------------------------
     *  Additional edge‑case tests
     * ------------------------------------------------------- */

    @Test
    public void testConvertArg_WhitespaceOnlyStringForStringType() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "   \t\n  ", String.class);
        // trimming yields empty string
        assertEquals("", result);
    }

    @Test
    public void testConvertArg_EmptyStringForNumericType() {
        RecordingContextAware ca = new RecordingContextAware();
        // NumberFormatException would be thrown inside Integer.valueOf; the method does not catch it,
        // so the exception propagates – we verify that behaviour.
        try {
            StringToObjectConverter.convertArg(ca, "", int.class);
            fail("Expected NumberFormatException");
        } catch (NumberFormatException e) {
            // expected
        }
    }

    @Test
    public void testCanBeBuiltFromSimpleString_NullPackage() {
        // Create an anonymous class in the default package (no package)
        class DefaultPackageClass {}
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(DefaultPackageClass.class));
    }
}
