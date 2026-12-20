package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.RedCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RedCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that just returns the supplied event
     * (or {@code null} if the event itself is {@code null}).
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Concrete {@link Converter} that always returns {@code null}.  Used to
     * exercise the behaviour of {@link RedCompositeConverter} when its child
     * converter produces a {@code null} result.
     */
    private static class NullReturningConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return null;
        }
    }

    /**
     * Sub‑class of {@link RedCompositeConverter} that exposes the protected
     * {@code getForegroundColorCode} method for direct testing.
     */
    private static class ExposedRedCompositeConverter extends RedCompositeConverter<String> {
        public String exposeGetForegroundColorCode(String event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Verify that the overridden {@code getForegroundColorCode} method returns
     * the exact constant defined in {@link ANSIConstants#RED_FG}.
     */
    @Test
    public void testGetForegroundColorCode() {
        ExposedRedCompositeConverter converter = new ExposedRedCompositeConverter();
        String code = converter.exposeGetForegroundColorCode("anyEvent");
        assertEquals("Foreground color code must be the RED constant",
                ANSIConstants.RED_FG, code);
    }

    /**
     * Normal usage: a non‑null event with a child converter that simply echoes the
     * event.  The result must contain the red ANSI code and the original message.
     */
    @Test
    public void testConvert_WithChildAndNonNullEvent() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        converter.setChildConverter(new EchoConverter());

        String message = "Hello, World!";
        String result = converter.convert(message);

        assertNotNull("Result must not be null for normal conversion", result);
        // The result should start with the red colour code.
        assertThat(result, startsWith(ANSIConstants.RED_FG));
        // The original payload must appear at the end of the result.
        assertThat(result, endsWith(message));
    }

    /**
     * Edge case: {@code null} event passed to {@code convert}.  The converter
     * must not throw an exception; the colour code should still be applied to the
     * string representation of {@code null} (i.e. the literal “null”).
     */
    @Test
    public void testConvert_NullEvent() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        converter.setChildConverter(new EchoConverter());

        String result = converter.convert(null);

        assertNotNull("Result must not be null when event is null", result);
        assertThat(result, startsWith(ANSIConstants.RED_FG));
        assertThat(result, endsWith("null"));
    }

    /**
     * Edge case: child converter returns {@code null}.  According to the contract
     * of {@link CompositeConverter}, a {@code null} child result should propagate
     * as {@code null} from {@code convert}.
     */
    @Test
    public void testConvert_ChildReturnsNull() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        converter.setChildConverter(new NullReturningConverter());

        String result = converter.convert("anyMessage");

        assertNull("Result should be null when child converter returns null", result);
    }

    /**
     * Edge case: no child converter is set.  The base implementation should
     * safely handle the missing child and return {@code null} rather than throwing
     * a {@link NullPointerException}.
     */
    @Test
    public void testConvert_NoChildConverter() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();

        String result = converter.convert("test");

        assertNull("Result should be null when no child converter is configured", result);
    }

    /**
     * Verify that {@code toString()} returns a non‑null, non‑empty description.
     * The exact format is not specified, but it must be usable for debugging.
     */
    @Test
    public void testToString_NotEmpty() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        String description = converter.toString();

        assertNotNull("toString() must not return null", description);
        assertFalse("toString() must not be empty", description.trim().isEmpty());
    }
}
