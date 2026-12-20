package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigInteger;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringToObjectConverter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li> {@link StringToObjectConverter#canBeBuiltFromSimpleString(Class)}</li>
 *   <li> {@link StringToObjectConverter#convertArg(ContextAware, String, Class)}</li>
 *   <li> {@link StringToObjectConverter#getValueOfMethod(Class)}</li>
 *   <li> {@link StringToObjectConverter#followsTheValueOfConvention(Class)}</li>
 *   <li> private helper methods exercised indirectly via {@code convertArg}</li>
 * </ul>
 * A minimal {@link ContextAware} implementation is provided to capture
 * informational and error messages without using any mocking framework.
 */
public class StringToObjectConverterTest {

    /** Simple {@link ContextAware} implementation that records the last info/error messages. */
    private static class RecordingContextAware implements ContextAware {
        private final List<String> infos = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override public void setContext(Context context) { /* no‑op */ }
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) { /* no‑op */ }

        @Override public void addInfo(String msg) {
            infos.add(msg);
        }
        @Override public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " : " + ex.getMessage());
        }
        @Override public void addWarn(String msg) { /* not needed */ }
        @Override public void addWarn(String msg, Throwable ex) { /* not needed */ }
        @Override public void addError(String msg) {
            errors.add(msg);
        }
        @Override public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getMessage());
        }

        List<String> getInfos()   { return infos; }
        List<String> getErrors()  { return errors; }
    }

    /** Simple enum used for conversion tests. */
    private enum SampleEnum { ALPHA, BETA }

    /** --------------------------------------------------------------------- *
     *  Tests for canBeBuiltFromSimpleString
     *  --------------------------------------------------------------------- */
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
        // BigInteger has a public static valueOf(String) method
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(BigInteger.class));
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
        // a custom class without valueOf and not in java.lang
        class NoValueOf {}
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(NoValueOf.class));
    }

    /** --------------------------------------------------------------------- *
     *  Tests for getValueOfMethod and followsTheValueOfConvention
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetValueOfMethod_ReturnsMethodWhenPresent() throws Exception {
        // BigInteger defines public static valueOf(String)
        java.lang.reflect.Method m = StringToObjectConverter.getValueOfMethod(BigInteger.class);
        assertNotNull(m);
        assertEquals("valueOf", m.getName());
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
        assertEquals(BigInteger.class, m.getReturnType());
    }

    @Test
    public void testGetValueOfMethod_ReturnsNullWhenAbsent() {
        assertNull(StringToObjectConverter.getValueOfMethod(Object.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_Positive() {
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(BigInteger.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_Negative() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(Object.class));
    }

    /** --------------------------------------------------------------------- *
     *  Tests for convertArg – primitive and simple object types
     *  --------------------------------------------------------------------- */
    @Test
    public void testConvertArg_NullInputReturnsNull() {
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
    public void testConvertArg_PrimitiveIntegers() {
        RecordingContextAware ca = new RecordingContextAware();
        assertEquals(Integer.valueOf(42),
                StringToObjectConverter.convertArg(ca, " 42 ", Integer.TYPE));
        assertEquals(Long.valueOf(123456789L),
                StringToObjectConverter.convertArg(ca, "123456789", Long.TYPE));
        assertEquals(Float.valueOf(3.14f),
                StringToObjectConverter.convertArg(ca, "3.14", Float.TYPE));
        assertEquals(Double.valueOf(2.71828),
                StringToObjectConverter.convertArg(ca, "2.71828", Double.TYPE));
    }

    @Test
    public void testConvertArg_BooleanParsing() {
        RecordingContextAware ca = new RecordingContextAware();
        assertEquals(Boolean.TRUE,
                StringToObjectConverter.convertArg(ca, "true", Boolean.TYPE));
        assertEquals(Boolean.FALSE,
                StringToObjectConverter.convertArg(ca, "FALSE", Boolean.TYPE));
        // any other token should result in null
        assertNull(StringToObjectConverter.convertArg(ca, "yes", Boolean.TYPE));
    }

    /** --------------------------------------------------------------------- *
     *  Tests for convertArg – Enum conversion
     *  --------------------------------------------------------------------- */
    @Test
    public void testConvertArg_EnumConversion() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "BETA", SampleEnum.class);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.BETA, result);
    }

    /** --------------------------------------------------------------------- *
     *  Tests for convertArg – valueOf convention (BigInteger)
     *  --------------------------------------------------------------------- */
    @Test
    public void testConvertArg_ValueOfConvention() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "9876543210", BigInteger.class);
        assertTrue(result instanceof BigInteger);
        assertEquals(new BigInteger("9876543210"), result);
    }

    /** --------------------------------------------------------------------- *
     *  Tests for convertArg – Charset handling
     *  --------------------------------------------------------------------- */
    @Test
    public void testConvertArg_CharsetNormal() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertTrue(result instanceof Charset);
        assertEquals(Charset.forName("UTF-8"), result);
        assertTrue(ca.getInfos().isEmpty());
        assertTrue(ca.getErrors().isEmpty());
    }

    @Test
    public void testConvertArg_CharsetNullStringMapsToDefault() {
        RecordingContextAware ca = new RecordingContextAware();
        Charset defaultCs = Charset.defaultCharset();
        Object result = StringToObjectConverter.convertArg(ca, CoreConstants.NULL_STR, Charset.class);
        assertEquals(defaultCs, result);
        // Verify the info message was recorded
        assertThat(ca.getInfos(), hasItem(containsString("Converting the string \"null\" as Charset.defaultCharset()")));
    }

    @Test
    public void testConvertArg_CharsetUnsupportedProducesError() {
        RecordingContextAware ca = new RecordingContextAware();
        String bogus = "this-charset-does-not-exist";
        Object result = StringToObjectConverter.convertArg(ca, bogus, Charset.class);
        assertNull(result);
        // Verify an error message was recorded
        assertThat(ca.getErrors(), hasItem(containsString("Failed to get charset [" + bogus + "]")));
    }

    /** --------------------------------------------------------------------- *
     *  Additional edge cases
     *  --------------------------------------------------------------------- */
    @Test
    public void testConvertArg_WhitespaceIsTrimmedForAllSupportedTypes() {
        RecordingContextAware ca = new RecordingContextAware();
        assertEquals(Integer.valueOf(7),
                StringToObjectConverter.convertArg(ca, "   7   ", Integer.TYPE));
        assertEquals(Boolean.FALSE,
                StringToObjectConverter.convertArg(ca, "  false  ", Boolean.TYPE));
        assertEquals("trimmed", StringToObjectConverter.convertArg(ca, "  trimmed  ", String.class));
    }

    @Test
    public void testConvertArg_UnsupportedTargetTypeReturnsNull() {
        RecordingContextAware ca = new RecordingContextAware();
        // Object.class is not supported by the conversion logic
        assertNull(StringToObjectConverter.convertArg(ca, "anything", Object.class));
    }
}
