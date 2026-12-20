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
import static org.hamcrest.Matchers.*;

public class StringToObjectConverterTest {

    /** Simple stub implementation of {@link ContextAware} that records messages. */
    private static class RecordingContextAware implements ContextAware {
        private final List<String> infos = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " " + ex); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " " + ex); }

        List<String> getInfos() { return infos; }
        List<String> getErrors() { return errors; }
    }

    /** A dummy class that follows the “valueOf(String)” convention. */
    public static class DummyValueOf {
        private final String payload;
        private DummyValueOf(String payload) { this.payload = payload; }

        public static DummyValueOf valueOf(String s) {
            return new DummyValueOf("converted:" + s);
        }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof DummyValueOf)) return false;
            return payload.equals(((DummyValueOf) o).payload);
        }

        @Override public int hashCode() { return payload.hashCode(); }
    }

    /** A simple enum used for enum‑conversion tests. */
    private enum Color { RED, GREEN, BLUE }

    /* --------------------------------------------------------------------- */
    /*  Tests for canBeBuiltFromSimpleString                                 */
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
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(DummyValueOf.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_Enum() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Color.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_Charset() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Charset.class));
    }

    @Test
    public void testCanBeBuiltFromSimpleString_Negative() {
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(java.util.Date.class));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for convertArg                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConvertArg_NullValueReturnsNull() {
        RecordingContextAware ca = new RecordingContextAware();
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));
    }

    @Test
    public void testConvertArg_StringTrims() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "  hello world  ", String.class);
        assertEquals("hello world", result);
    }

    @Test
    public void testConvertArg_PrimitiveConversions() {
        RecordingContextAware ca = new RecordingContextAware();

        assertEquals(Integer.valueOf(42),
                StringToObjectConverter.convertArg(ca, " 42 ", Integer.TYPE));

        assertEquals(Long.valueOf(1234567890123L),
                StringToObjectConverter.convertArg(ca, "1234567890123", Long.TYPE));

        assertEquals(Float.valueOf(3.14f),
                StringToObjectConverter.convertArg(ca, "3.14", Float.TYPE));

        assertEquals(Double.valueOf(2.71828),
                StringToObjectConverter.convertArg(ca, "2.71828", Double.TYPE));

        assertEquals(Boolean.TRUE,
                StringToObjectConverter.convertArg(ca, "TrUe", Boolean.TYPE));

        assertEquals(Boolean.FALSE,
                StringToObjectConverter.convertArg(ca, " false ", Boolean.TYPE));

        // Invalid boolean string should fall through and return null
        assertNull(StringToObjectConverter.convertArg(ca, "maybe", Boolean.TYPE));
    }

    @Test
    public void testConvertArg_EnumConversion() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "RED", Color.class);
        assertEquals(Color.RED, result);
    }

    @Test
    public void testConvertArg_ValueOfConvention() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "test", DummyValueOf.class);
        assertEquals(new DummyValueOf("converted:test"), result);
    }

    @Test
    public void testConvertArg_CharsetNullString() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, CoreConstants.NULL_STR, Charset.class);
        assertEquals(Charset.defaultCharset(), result);
        assertThat(ca.getInfos(), hasItem(containsString("Converting the string \"null\" as Charset.defaultCharset()")));
    }

    @Test
    public void testConvertArg_CharsetSupported() {
        RecordingContextAware ca = new RecordingContextAware();
        Charset utf8 = Charset.forName("UTF-8");
        Object result = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertEquals(utf8, result);
        assertTrue(ca.getErrors().isEmpty());
    }

    @Test
    public void testConvertArg_CharsetUnsupported() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "UNSUPPORTED_CHARSET", Charset.class);
        assertNull(result);
        assertThat(ca.getErrors(), hasItem(containsString("Failed to get charset [UNSUPPORTED_CHARSET]")));
    }

    @Test
    public void testConvertArg_UnsupportedTypeReturnsNull() {
        RecordingContextAware ca = new RecordingContextAware();
        Object result = StringToObjectConverter.convertArg(ca, "123", java.util.Date.class);
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getValueOfMethod & followsTheValueOfConvention              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValueOfMethod_Found() throws Exception {
        Method m = StringToObjectConverter.getValueOfMethod(DummyValueOf.class);
        assertNotNull(m);
        assertEquals("valueOf", m.getName());
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
    }

    @Test
    public void testGetValueOfMethod_NotFound() {
        Method m = StringToObjectConverter.getValueOfMethod(java.util.Date.class);
        assertNull(m);
    }

    @Test
    public void testFollowsTheValueOfConvention_True() {
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(DummyValueOf.class));
    }

    @Test
    public void testFollowsTheValueOfConvention_False() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(java.util.Date.class));
    }

    /* --------------------------------------------------------------------- */
    /*  Test for isBuildableFromSimpleString (always false)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsBuildableFromSimpleString_AlwaysFalse() {
        StringToObjectConverter converter = new StringToObjectConverter();
        assertFalse(converter.isBuildableFromSimpleString());
    }
}
