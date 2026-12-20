package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldMagentaCompositeConverterTest {

    /**
     * Helper {@link Converter} implementation that simply returns a predetermined string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            return value;
        }
    }

    /**
     * Verifies that {@code getForegroundColorCode(..)} always returns the bold‑magenta
     * ANSI sequence, regardless of the supplied event (including {@code null}).
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        BoldMagentaCompositeConverter<String> converter = new BoldMagentaCompositeConverter<>();

        // Use reflection to make the protected method accessible
        java.lang.reflect.Method method = BoldMagentaCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String resultWithNull = (String) method.invoke(converter, (Object) null);
        String resultWithEvent = (String) method.invoke(converter, "any-event");

        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertThat(resultWithNull, is(expected));
        assertThat(resultWithEvent, is(expected));
    }

    /**
     * Checks that the converter correctly wraps the output of its child converter with
     * the bold‑magenta ANSI codes.
     */
    @Test
    public void testConvertWrapsChildOutput() {
        // Arrange
        BoldMagentaCompositeConverter<String> converter = new BoldMagentaCompositeConverter<>();
        String childOutput = "payload";
        FixedStringConverter child = new FixedStringConverter(childOutput);
        converter.setChildConverter(child);

        // Act
        String result = converter.convert("any-event");

        // Assert
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, endsWith(childOutput));
        // The whole result should be exactly prefix + child output (the base class does not add a reset code)
        assertThat(result, is(expectedPrefix + childOutput));
    }

    /**
     * Ensures that calling {@code convert(..)} without a child converter does not throw
     * and returns {@code null}, which is the contract of {@link CompositeConverter}.
     */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        BoldMagentaCompositeConverter<String> converter = new BoldMagentaCompositeConverter<>();

        // No child converter is set
        String result = converter.convert("event");

        assertNull(result);
    }

    /**
     * Verifies that a {@code null} value returned by the child converter is handled
     * gracefully – the result should be just the colour code (no NPE).
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        BoldMagentaCompositeConverter<String> converter = new BoldMagentaCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter(null);
        converter.setChildConverter(child);

        String result = converter.convert("event");

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        // The base implementation concatenates the colour code with the child output,
        // so a null child output yields only the colour code.
        assertThat(result, is(expectedPrefix));
    }
}
