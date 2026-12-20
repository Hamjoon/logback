package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BlackCompositeConverterTest {

    /**
     * Helper converter that simply returns the string supplied at construction time.
     */
    private static class StubConverter extends Converter<Object> {
        private final String payload;

        StubConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /**
     * Exposes the protected {@code getForegroundColorCode} method so we can test it directly.
     */
    private static class ExposedBlackCompositeConverter extends BlackCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * 1. Verify that the protected method returns the expected ANSI constant.
     */
    @Test
    public void testGetForegroundColorCodeReturnsBlack() {
        ExposedBlackCompositeConverter converter = new ExposedBlackCompositeConverter();
        String code = converter.getForegroundColorCode(null);
        assertEquals("Foreground color code should be the black ANSI constant",
                ANSIConstants.BLACK_FG, code);
    }

    /**
     * 2. Basic conversion – child converter returns a simple string.
     *    The output must start with the black colour code and end with the reset code.
     */
    @Test
    public void testConvertWithSimpleChild() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        StubConverter child = new StubConverter("hello");
        converter.setChildConverter(child);

        String result = converter.convert(null);

        assertNotNull("Result must not be null", result);
        assertTrue("Result should start with black colour code",
                result.startsWith(ANSIConstants.BLACK_FG));
        assertTrue("Result should contain the original child output",
                result.contains("hello"));
        assertTrue("Result should end with the reset colour code",
                result.endsWith(ANSIConstants.DEFAULT_FG));
    }

    /**
     * 3. Edge case – child converter is {@code null}.
     *    According to the contract of {@link CompositeConverter#convert(Object)},
     *    a {@code null} child should result in {@code null} being returned.
     */
    @Test
    public void testConvertWithNullChild() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(null);

        String result = converter.convert(null);
        assertNull("When child converter is null the result should be null", result);
    }

    /**
     * 4. Verify lifecycle methods – start/stop/isStarted.
     */
    @Test
    public void testLifecycle() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * 5. Verify that option handling does not affect colour code generation.
     */
    @Test
    public void testOptionListDoesNotInfluenceColorCode() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // Provide a non‑empty option list – the implementation of BlackCompositeConverter
        // does not use options, but we still ensure no exception is thrown.
        List<String> options = Collections.singletonList("unusedOption");
        converter.setOptionList(options);

        // Child that returns a known payload
        StubConverter child = new StubConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(null);
        assertNotNull(result);
        assertTrue(result.startsWith(ANSIConstants.BLACK_FG));
        assertTrue(result.contains("payload"));
    }

    /**
     * 6. Verify that {@code toString()} returns a non‑null, non‑empty description.
     */
    @Test
    public void testToStringNotEmpty() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString() must not return null", description);
        assertFalse("toString() must not return an empty string", description.trim().isEmpty());
    }

    /**
     * 7. Verify that {@code getFirstOption()} returns {@code null} when no options are set.
     */
    @Test
    public void testGetFirstOptionWhenNoneSet() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        assertNull("First option should be null when no options are supplied", converter.getFirstOption());
    }

    /**
     * 8. Verify that {@code getFormattingInfo()} never returns {@code null}.
     *    The base class initialises a default {@link FormatInfo}.
     */
    @Test
    public void testGetFormattingInfoNotNull() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        assertNotNull("FormattingInfo must never be null", converter.getFormattingInfo());
    }

    /**
     * 9. Verify that adding a status does not throw an exception.
     */
    @Test
    public void testAddStatusDoesNotThrow() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        // We use a minimal stub Status implementation (anonymous class) because the library
        // does not expose a concrete public Status class.
        Status status = new Status() {
            @Override public int getLevel() { return 0; }
            @Override public String getMessage() { return "test"; }
            @Override public Throwable getThrowable() { return null; }
        };
        // The method is void; the test passes if no exception is thrown.
        converter.addStatus(status);
    }

    /**
     * 10. Verify that {@code write(StringBuilder, Object)} correctly appends coloured text.
     */
    @Test
    public void testWriteAppendsColoredText() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        StubConverter child = new StubConverter("write-test");
        converter.setChildConverter(child);

        StringBuilder sb = new StringBuilder();
        converter.write(sb, null);

        String output = sb.toString();
        assertTrue(output.startsWith(ANSIConstants.BLACK_FG));
        assertTrue(output.contains("write-test"));
        assertTrue(output.endsWith(ANSIConstants.DEFAULT_FG));
    }
}
