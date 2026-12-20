package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WhiteCompositeConverterTest {

    /** 
     * Helper concrete implementation of WhiteCompositeConverter for the tests.
     * The generic type is {@code String} – any event object can be used because
     * the converter does not depend on the event content.
     */
    private static class TestWhiteCompositeConverter extends WhiteCompositeConverter<String> {
        // No additional behaviour required – all logic lives in the super‑classes.
    }

    /**
     * Simple child converter that returns a predetermined string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String result;

        FixedStringConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            return result;
        }
    }

    /**
     * Verify that the overridden method {@code getForegroundColorCode} always
     * returns the white ANSI foreground constant, irrespective of the supplied
     * event (including {@code null}).
     */
    @Test
    public void testGetForegroundColorCodeReturnsWhite() {
        TestWhiteCompositeConverter converter = new TestWhiteCompositeConverter();

        // Normal (non‑null) event
        assertEquals(ANSIConstants.WHITE_FG, converter.getForegroundColorCode("any event"));

        // Null event – the implementation does not use the event at all
        assertEquals(ANSIConstants.WHITE_FG, converter.getForegroundColorCode(null));
    }

    /**
     * The {@code convert} method (inherited from {@link CompositeConverter})
     * should delegate to the child converter, then wrap the result with the
     * white foreground code followed by the default reset code.
     */
    @Test
    public void testConvertWrapsChildOutput() {
        TestWhiteCompositeConverter converter = new TestWhiteCompositeConverter();
        converter.setChildConverter(new FixedStringConverter("payload"));

        String result = converter.convert("ignored event");

        // Expected pattern: WHITE_FG + payload + DEFAULT_FG
        String expected = ANSIConstants.WHITE_FG + "payload" + ANSIConstants.DEFAULT_FG;
        assertEquals(expected, result);
    }

    /**
     * When the child converter returns an empty string, the wrapper codes should
     * still be present – the result must be the two ANSI codes with nothing in
     * between.
     */
    @Test
    public void testConvertWithEmptyChildOutput() {
        TestWhiteCompositeConverter converter = new TestWhiteCompositeConverter();
        converter.setChildConverter(new FixedStringConverter(""));

        String result = converter.convert("event");

        String expected = ANSIConstants.WHITE_FG + "" + ANSIConstants.DEFAULT_FG;
        assertEquals(expected, result);
    }

    /**
     * The converter should be tolerant of a {@code null} event object.
     * The child receives the {@code null} event; our test child simply returns a
     * constant string, so the surrounding colour codes must still be applied.
     */
    @Test
    public void testConvertWithNullEvent() {
        TestWhiteCompositeConverter converter = new TestWhiteCompositeConverter();
        converter.setChildConverter(new FixedStringConverter("null‑event‑test"));

        String result = converter.convert(null);

        String expected = ANSIConstants.WHITE_FG + "null‑event‑test" + ANSIConstants.DEFAULT_FG;
        assertEquals(expected, result);
    }

    /**
     * If no child converter has been set, {@code convert} is expected to fail.
     * The concrete implementation in {@link CompositeConverter} throws a
     * {@link NullPointerException} when it tries to invoke {@code child.convert}.
     */
    @Test(expected = NullPointerException.class)
    public void testConvertWithoutChildConverterThrows() {
        TestWhiteCompositeConverter converter = new TestWhiteCompositeConverter();
        // Do NOT set a child converter
        converter.convert("anything");
    }

    /**
     * Verify that the {@code toString} method (inherited from {@link CompositeConverter})
     * does not throw and returns a non‑null value that contains the class name.
     */
    @Test
    public void testToStringIsNonNullAndDescriptive() {
        TestWhiteCompositeConverter converter = new TestWhiteCompositeConverter();
        String s = converter.toString();
        assertNotNull(s);
        assertThat(s, containsString(WhiteCompositeConverter.class.getSimpleName()));
    }

    /**
     * The {@code setChildConverter} / {@code getChildConverter} pair should store
     * and retrieve the exact instance that was supplied.
     */
    @Test
    public void testChildConverterGetterSetter() {
        TestWhiteCompositeConverter converter = new TestWhiteCompositeConverter();
        FixedStringConverter child = new FixedStringConverter("x");
        converter.setChildConverter(child);
        assertSame(child, converter.getChildConverter());
    }

    /**
     * Although the converter does not use {@code FormattingInfo}, the setter
     * inherited from {@link FormattingConverter} must accept a {@code null}
     * argument without throwing.
     */
    @Test
    public void testSetFormattingInfoAllowsNull() {
        TestWhiteCompositeConverter converter = new TestWhiteCompositeConverter();
        // The method is final in FormattingConverter; we just ensure it does not NPE.
        converter.setFormattingInfo(null);
        // No assertion – the test passes if no exception is thrown.
    }

    /**
     * Verify that lifecycle methods work – the converter should start and stop
     * without error and report its state correctly.
     */
    @Test
    public void testLifeCycleStartStop() {
        TestWhiteCompositeConverter converter = new TestWhiteCompositeConverter();
        assertFalse(converter.isStarted());

        converter.start();
        assertTrue(converter.isStarted());

        converter.stop();
        assertFalse(converter.isStarted());
    }

    /**
     * The converter implements {@link ContextAware}. Setting and retrieving a
     * {@link Context} should work with a simple stub implementation.
     */
    @Test
    public void testContextAwareSetGet() {
        TestWhiteCompositeConverter converter = new TestWhiteCompositeConverter();

        // Minimal stub Context (no behaviour needed for the test)
        Context stubContext = new Context() {
            @Override public String getName() { return "stub"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
        };

        converter.setContext(stubContext);
        assertSame(stubContext, converter.getContext());
    }
}
