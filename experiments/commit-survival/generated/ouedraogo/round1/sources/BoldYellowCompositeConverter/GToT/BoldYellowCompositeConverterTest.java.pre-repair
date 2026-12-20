package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BoldYellowCompositeConverterTest {

    /**
     * Helper method to invoke the protected {@code getForegroundColorCode}
     * on a {@link BoldYellowCompositeConverter} instance via reflection.
     */
    private String invokeGetForegroundColorCode(BoldYellowCompositeConverter<?> converter, Object event) {
        try {
            Method m = BoldYellowCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(converter, event);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * A minimal {@link Converter} implementation that simply returns the
     * string representation of the supplied event.
     */
    private static class EchoConverter<E> extends Converter<E> {
        @Override
        public String convert(E event) {
            return event == null ? null : event.toString();
        }
    }

    /**
     * 1. Verify that the protected method {@code getForegroundColorCode}
     *    always returns the ANSI sequence for bold yellow, regardless of the
     *    event (including a {@code null} event).
     */
    @Test
    public void testGetForegroundColorCodeAlwaysBoldYellow() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();

        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;

        // Normal (non‑null) event
        assertEquals(expected, invokeGetForegroundColorCode(converter, "any event"));

        // Null event – the method should not throw and must still return the codes
        assertEquals(expected, invokeGetForegroundColorCode(converter, null));
    }

    /**
     * 2. Verify that {@code convert} correctly prefixes the child converter's
     *    output with the bold‑yellow ANSI codes.
     *    The expected format is:
     *        BOLD + YELLOW_FG + <child output>
     */
    @Test
    public void testConvertPrefixesChildOutputWithBoldYellow() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new EchoConverter<>());

        // The converter hierarchy must be started before conversion
        converter.start();

        String event = "HelloWorld";
        String result = converter.convert(event);

        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG + event;
        assertEquals(expected, result);
    }

    /**
     * 3. Edge case – the child converter returns {@code null}.
     *    In this situation the {@code convert} method should still return the
     *    ANSI prefix followed by {@code null} (i.e. the string “null”) because
     *    the base implementation concatenates the prefix with the string
     *    returned from the child.
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new Converter<String>() {
            @Override
            public String convert(String event) {
                return null; // explicit null return
            }
        });
        converter.start();

        String result = converter.convert("anyEvent");

        // Expected: prefix + "null"
        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG + "null";
        assertEquals(expected, result);
    }

    /**
     * 4. Edge case – no child converter has been set.
     *    According to the contract of {@link CompositeConverter},
     *    {@code convert} should return {@code null} when there is no child.
     */
    @Test
    public void testConvertWithoutChildConverterReturnsNull() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();
        converter.start(); // start the converter even though it has no child

        String result = converter.convert("event");
        assertNull(result);
    }

    /**
     * 5. Edge case – {@code convert} is invoked with a {@code null} event.
     *    The child converter (EchoConverter) returns {@code null} for a null
     *    event, therefore the final result should be the ANSI prefix followed
     *    by the string “null”.
     */
    @Test
    public void testConvertWithNullEvent() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new EchoConverter<>());
        converter.start();

        String result = converter.convert(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG + "null";
        assertEquals(expected, result);
    }
}
