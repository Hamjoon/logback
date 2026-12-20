package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldCyanCompositeConverterTest {

    /**
     * Simple concrete Converter that returns a predefined string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String result;

        FixedStringConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(Object event) {
            return result;
        }
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method always returns the
     * concatenation of {@link ANSIConstants#BOLD} and {@link ANSIConstants#CYAN_FG},
     * even when the event argument is {@code null}.
     */
    @Test
    public void testGetForegroundColorCode() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        String code = converter.getForegroundColorCode(null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG, code);
    }

    /**
     * Basic functional test: when a child converter is present, {@code convert}
     * should wrap the child output with the bold‑cyan ANSI prefix.
     */
    @Test
    public void testConvertWithChildConverter() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        String childOutput = "hello world";
        converter.setChildConverter(new FixedStringConverter(childOutput));

        String result = converter.convert(new Object());

        // The result must start with the expected ANSI prefix
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));
        // The result must contain the child output
        assertThat(result, containsString(childOutput));
    }

    /**
     * Edge case: child converter returns {@code null}. The implementation should
     * not throw an exception; the returned string should consist only of the
     * color prefix (and possibly a suffix added by the base class). We assert that
     * no {@code NullPointerException} is thrown and that the prefix is present.
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter(null));

        String result = null;
        try {
            result = converter.convert(new Object());
        } catch (Exception e) {
            fail("convert() should not throw an exception when child returns null, but got: " + e);
        }

        assertNotNull("Result should not be null even if child returns null", result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));
    }

    /**
     * Edge case: no child converter has been set. According to the contract of
     * {@link CompositeConverter}, calling {@code convert} without a child should
     * result in a {@code IllegalStateException}. The test verifies this behaviour.
     */
    @Test(expected = IllegalStateException.class)
    public void testConvertWithoutChildConverterThrows() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        // Do NOT set a child converter
        converter.convert(new Object());
    }

    /**
     * Directly test the protected {@code transform} method with various inputs.
     * This method is the core of the colour‑wrapping logic.
     */
    @Test
    public void testTransformVariousInputs() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        // Normal string
        String transformed = converter.transform(new Object(), "payload");
        assertThat(transformed, startsWith(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));
        assertThat(transformed, containsString("payload"));

        // Empty string
        String emptyTransformed = converter.transform(new Object(), "");
        assertThat(emptyTransformed, startsWith(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));
        assertThat(emptyTransformed, endsWith("")); // just ensure no NPE

        // Null input string – should be treated as empty (no NPE)
        String nullInput = converter.transform(new Object(), null);
        assertThat(nullInput, startsWith(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));
    }
}
