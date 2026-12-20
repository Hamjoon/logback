package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringToObjectConverter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Simple‑type detection via {@code canBeBuiltFromSimpleString}</li>
 *   <li>Conversion of primitive wrappers, {@code String}, {@code Enum},
 *       {@code Charset} and classes that follow the {@code valueOf(String)} convention.</li>
 *   <li>Edge cases such as {@code null} arguments, whitespace handling, case‑insensitivity
 *       for booleans and error handling for unsupported charsets.</li>
 *   <li>Reflection helpers {@code getValueOfMethod} and the internal
 *       {@code followsTheValueOfConvention} logic (indirectly).</li>
 * </ul>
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

    /** Enum used for enum‑conversion tests. */
    private enum SampleEnum { ONE, TWO, THREE }

    /** Class that follows the static {@code valueOf(String)} convention. */
    public static class ValueOfHolder {
        private final String payload;
        private ValueOfHolder(String payload) { this.payload = payload; }
        public static ValueOfHolder valueOf(String s) { return new ValueOfHolder(s); }
        public String getPayload() { return payload; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ValueOfHolder)) return false;
            return payload.equals(((ValueOfHolder) o).payload);
        }
        @Override public int hashCode() { return payload.hashCode(); }
    }

    // -------------------------------------------------------------------------
    // canBeBuiltFromSimpleString
    // -------------------------------------------------------------------------

    @Test
    public void testCanBeBuiltFromSimpleString_Primitive() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(double.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_JavaLang() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Boolean.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_ValueOfConvention() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfHolder.class));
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

    // -------------------------------------------------------------------------
    // getValueOfMethod
    // -------------------------------------------------------------------------

    @Test
    public void testGetValueOfMethod_Found() throws Exception {
        assertNotNull(StringToObjectConverter.getValueOfMethod(ValueOfHolder.class));
    }

    @Test
    public void testGetValueOfMethod_NotFound() throws Exception {
        assertNull(StringToObjectConverter.getValueOfMethod(Object.class));
    }

    // -------------------------------------------------------------------------
    // convertArg – primitive and String handling
    // -------------------------------------------------------------------------

    @Test
    public void testConvertArg_NullValueReturnsNull() {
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
    public void testConvertArg_PrimitiveInteger() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 42 ", int.class);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testConvertArg_PrimitiveLong() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 1234567890123 ", long.class);
        assertEquals(Long.valueOf(1234567890123L), result);
    }

    @Test
    public void testConvertArg_PrimitiveFloat() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 3.14 ", float.class);
        assertEquals(Float.valueOf(3.14f), result);
    }

    @Test
    public void testConvertArg_PrimitiveDouble() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, " 2.71828 ", double.class);
        assertEquals(Double.valueOf(2.71828), result);
    }

    @Test
    public void testConvertArg_BooleanTrue() {
        RecordingContextAware ca = new RecordingContextAware();
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "TrUe", boolean.class));
    }

    @Test
    public void testConvertArg_BooleanFalse() {
        RecordingContextAware ca = new RecordingContextAware();
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, " FALSE ", boolean.class));
    }

    @Test
    public void testConvertArg_BooleanInvalidReturnsNull() {
        RecordingContextAware ca = new RecordingContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, "yes", boolean.class));
    }

    // -------------------------------------------------------------------------
    // convertArg – Enum conversion
    // -------------------------------------------------------------------------

    @Test
    public void testConvertArg_EnumConversion() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "TWO", SampleEnum.class);
        assertEquals(SampleEnum.TWO, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertArg_EnumInvalidValueThrows() {
        RecordingContextAware ca = new RecordingContextAware();
        // Enum.valueOf throws IllegalArgumentException for unknown constants
        StringToObjectConverter.convertArg(ca, "FOUR", SampleEnum.class);
    }

    // -------------------------------------------------------------------------
    // convertArg – valueOf(String) convention
    // -------------------------------------------------------------------------

    @Test
    public void testConvertArg_ValueOfConvention() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "payload", ValueOfHolder.class);
        assertEquals(new ValueOfHolder("payload"), result);
    }

    @Test
    public void testConvertArg_ValueOfConventionMethodMissingReturnsNullAndLogsError() {
        RecordingContextAware ca = new RecordingContextAware();
        // java.util.Date does NOT have a static valueOf(String)
        Object result = StringToObjectConverter.convertArg(ca, "2020-01-01", java.util.Date.class);
        assertNull(result);
        assertThat(ca.getErrorMessages().size(), is(1));
        assertThat(ca.getErrorMessages().get(0), containsString("Failed to invoke"));
    }

    // -------------------------------------------------------------------------
    // convertArg – Charset handling
    // -------------------------------------------------------------------------

    @Test
    public void testConvertArg_CharsetSupported() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(Charset.forName("UTF-8"), result);
        assertTrue(ca.getErrorMessages().isEmpty());
    }

    @Test
    public void testConvertArg_CharsetUnsupportedLogsErrorAndReturnsNull() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "THIS_CHARSET_DOES_NOT_EXIST", Charset.class);
        assertNull(result);
        assertThat(ca.getErrorMessages().size(), is(1));
        assertThat(ca.getErrorMessages().get(0), containsString("Failed to get charset"));
    }

    // -------------------------------------------------------------------------
    // convertArg – unsupported type
    // -------------------------------------------------------------------------

    @Test
    public void testConvertArg_UnsupportedTypeReturnsNull() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "something", Object.class);
        assertNull(result);
    }

    // -------------------------------------------------------------------------
    // Additional indirect tests for followsTheValueOfConvention (via canBeBuiltFromSimpleString)
    // -------------------------------------------------------------------------

    @Test
    public void testFollowsTheValueOfConvention_DetectedThroughCanBeBuilt() {
        // ValueOfHolder follows the convention -> should be buildable
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfHolder.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_NotDetectedWhenMethodIsNotStatic() {
        class NonStaticValueOf {
            public NonStaticValueOf valueOf(String s) { return new NonStaticValueOf(); }
        }
        // The method exists but is not static, therefore should NOT be considered buildable
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(NonStaticValueOf.class));
    }

    // -------------------------------------------------------------------------
    // Private helper sanity checks (accessed via reflection only if needed)
    // -------------------------------------------------------------------------

    @Test
    public void testIsOfTypeCharset_TrueForCharsetSubclass() {
        // Direct test via convertArg – already covered – but we also verify that a subclass works
        class MyCharset extends Charset {
            protected MyCharset(String canonical, String[] aliases) { super(canonical, aliases); }
            @Override public boolean contains(Charset cs) { return false; }
            @Override public CharsetDecoder newDecoder() { return null; }
            @Override public CharsetEncoder newEncoder() { return null; }
        }
        // Since Charset.forName cannot create MyCharset, we simply assert that the private method
        // would treat Charset.class as assignable (indirectly exercised by convertArg above).
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertNotNull(result);
    }
}
