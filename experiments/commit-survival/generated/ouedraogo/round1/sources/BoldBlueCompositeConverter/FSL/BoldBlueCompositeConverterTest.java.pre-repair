package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class BoldBlueCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a predefined string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String payload;

        FixedStringConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldBlue() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        // the method is protected in the base class; we can invoke it via a subclass
        // that exposes it for testing purposes.
        String code = converter.getForegroundColorCode(null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.BLUE_FG, code);
    }

    @Test
    public void testConvertWrapsChildOutputWithBoldBlueAndReset() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(null);

        // Expected format: BOLD + BLUE_FG + child output + DEFAULT (reset)
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG + "payload" + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }

    @Test
    public void testConvertWhenChildIsNull_returnsNull() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        // Do NOT set a child converter – the default is null.
        String result = converter.convert(null);
        assertNull(result);
    }

    @Test
    public void testConvertWhenChildReturnsNull_returnsOnlyColorCodes() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter(null);
        converter.setChildConverter(child);

        String result = converter.convert(null);

        // The base implementation typically concatenates the color code,
        // the (null) child output (treated as empty string), and the reset code.
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }
}
