package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GrayCompositeConverterTest {

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method so it can be tested directly.
     */
    private static class ExposedGrayCompositeConverter<E> extends GrayCompositeConverter<E> {
        @Override
        public String getForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Minimal concrete {@link Converter} implementation that simply returns a
     * pre‑configured string.  It is used as the child converter of
     * {@link GrayCompositeConverter}.
     */
    private static class FixedStringConverter<E> extends Converter<E> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(E event) {
            return value;
        }
    }

    /**
     * Test that {@code GrayCompositeConverter#getForegroundColorCode} returns the
     * exact ANSI code combination defined for gray (bold + black foreground).
     */
    @Test
    public void testGetForegroundColorCode() {
        ExposedGrayCompositeConverter<String> converter = new ExposedGrayCompositeConverter<>();
        String code = converter.getForegroundColorCode("anyEvent");

        // According to ANSIConstants, gray is represented by BOLD + BLACK_FG
        assertThat(code, is(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
    }

    /**
     * Verify that {@code GrayCompositeConverter#convert} correctly wraps the
     * child converter's output with the ANSI escape sequence for gray.
     *
     * Expected format (based on {@link ForegroundCompositeConverterBase} contract):
     *   ESC + BOLD + BLACK_FG + childOutput + ESC + DEFAULT
     */
    @Test
    public void testConvertWrapsChildOutput() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();

        // Child that returns a simple message
        FixedStringConverter<String> child = new FixedStringConverter<>("hello");
        converter.setChildConverter(child);

        String result = converter.convert("event");

        // The result must start with the ESC prefix followed by the gray color code
        String expectedPrefix = ANSIConstants.ESC + ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertThat(result, startsWith(expectedPrefix));

        // It must contain the original child output
        assertThat(result, containsString("hello"));

        // It must end with the reset sequence (DEFAULT)
        String expectedSuffix = ANSIConstants.ESC + ANSIConstants.DEFAULT;
        assertThat(result, endsWith(expectedSuffix));
    }

    /**
     * When the child converter returns {@code null}, the composite converter should
     * also return {@code null} (no ANSI codes are added around a null payload).
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        FixedStringConverter<String> child = new FixedStringConverter<>(null);
        converter.setChildConverter(child);

        String result = converter.convert("event");
        assertNull(result);
    }

    /**
     * If no child converter has been set, {@code convert} should gracefully return
     * {@code null} rather than throwing a {@link NullPointerException}.
     */
    @Test
    public void testConvertWithoutChildConverter() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        // Do NOT set a child converter
        String result = converter.convert("event");
        assertNull(result);
    }

    /**
     * Passing a {@code null} event to {@code convert} should not cause a failure.
     * The child converter receives the same {@code null} event and the
     * resulting string (if any) is still wrapped with the gray ANSI code.
     */
    @Test
    public void testConvertWithNullEvent() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        FixedStringConverter<String> child = new FixedStringConverter<>("payload");
        converter.setChildConverter(child);

        String result = converter.convert(null);

        // Verify proper ANSI wrapping even when the event itself is null
        String expectedPrefix = ANSIConstants.ESC + ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.ESC + ANSIConstants.DEFAULT;

        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, endsWith(expectedSuffix));
        assertThat(result, containsString("payload"));
    }
}
