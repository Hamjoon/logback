package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldCyanCompositeConverterTest {

    /**
     * A minimal concrete {@link Converter} implementation that simply returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String fixedResult;

        FixedStringConverter(String fixedResult) {
            this.fixedResult = fixedResult;
        }

        @Override
        public String convert(String event) {
            // ignore the event; always return the fixed string
            return fixedResult;
        }
    }

    /**
     * Verify that {@link BoldCyanCompositeConverter#getForegroundColorCode(Object)} returns the
     * expected ANSI sequence (bold + cyan foreground).
     */
    @Test
    public void testGetForegroundColorCode() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        String code = converter.getForegroundColorCode("any-event");
        assertThat("Foreground color code must be BOLD + CYAN_FG",
                code, is(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));
    }

    /**
     * Test the protected {@code transform} method when the incoming string is non‑null.
     * Expected result: BOLD + CYAN_FG + input + ANSIConstants.DEFAULT.
     */
    @Test
    public void testTransformWithNonNullInput() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        String input = "payload";
        String transformed = converter.transform("event", input);
        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG + input + ANSIConstants.DEFAULT;
        assertEquals("Transform should wrap the input with bold cyan and reset code", expected, transformed);
    }

    /**
     * Test the protected {@code transform} method when the incoming string is {@code null}.
     * Expected result: {@code null} (no wrapping should be applied).
     */
    @Test
    public void testTransformWithNullInput() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        String transformed = converter.transform("event", null);
        assertNull("Transform should return null when input is null", transformed);
    }

    /**
     * Verify that {@link CompositeConverter#convert(Object)} correctly delegates to the child
     * converter and then applies the colour wrapping.
     */
    @Test
    public void testConvertUsesChildAndWrapping() {
        // child that returns a deterministic string
        FixedStringConverter child = new FixedStringConverter("child-output");

        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(child);

        // invoke convert – the event itself is irrelevant for this concrete converter
        String result = converter.convert("irrelevant-event");

        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG + "child-output" + ANSIConstants.DEFAULT;
        assertEquals("convert should wrap child output with bold cyan ANSI codes", expected, result);
    }

    /**
     * Ensure that when the child converter returns {@code null}, the overall conversion result
     * is also {@code null} (the wrapper must not introduce a non‑null value).
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        FixedStringConverter child = new FixedStringConverter(null);
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(child);

        String result = converter.convert("event");
        assertNull("Result should be null when child converter returns null", result);
    }

    /**
     * The converter should be usable without an explicit child converter (i.e. without a
     * {@code NullPointerException}). In such a case the base implementation returns {@code null}.
     */
    @Test
    public void testConvertWithoutChildConverter() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        // No child is set
        String result = converter.convert("event");
        assertNull("Result should be null when no child converter is configured", result);
    }
}
