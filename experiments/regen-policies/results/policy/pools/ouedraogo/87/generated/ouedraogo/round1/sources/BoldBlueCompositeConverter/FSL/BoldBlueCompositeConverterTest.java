package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;

public class BoldBlueCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that always returns the same
     * {@code String} regardless of the event.  This allows us to focus the
     * tests on the behaviour of {@link BoldBlueCompositeConverter} without
     * needing any of the heavy‑weight Logback infrastructure.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    @Test
    public void getForegroundColorCode_returnsBoldBlue() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        // the method does not depend on the event instance, therefore null is fine
        String code = converter.getForegroundColorCode(null);
        assertEquals("Bold + Blue foreground code should be returned",
                BOLD + BLUE_FG, code);
    }

    @Test
    public void convert_wrapsChildOutputWithBoldBlueAndReset() {
        BoldBlueCompositeConverter<Object> parent = new BoldBlueCompositeConverter<>();
        parent.setChildConverter(new FixedStringConverter("payload"));
        parent.start();                       // LifeCycle start – required by the base class

        String result = parent.convert(new Object());

        // Expected format: <bold><blue>payload<reset>
        String expected = BOLD + BLUE_FG + "payload" + DEFAULT;
        assertEquals("Converted string should be wrapped with bold‑blue ANSI codes and reset",
                expected, result);
    }

    @Test
    public void convert_withEmptyChildOutput_returnsOnlyAnsiCodes() {
        BoldBlueCompositeConverter<Object> parent = new BoldBlueCompositeConverter<>();
        parent.setChildConverter(new FixedStringConverter(""));
        parent.start();

        String result = parent.convert(new Object());

        // Empty payload – we still expect the reset code after the colour codes
        String expected = BOLD + BLUE_FG + "" + DEFAULT;
        assertEquals("Empty child output should still be wrapped with colour codes",
                expected, result);
    }

    @Test
    public void convert_whenChildConverterReturnsNull_returnsOnlyColourCodesAndReset() {
        BoldBlueCompositeConverter<Object> parent = new BoldBlueCompositeConverter<>();
        parent.setChildConverter(new FixedStringConverter(null));
        parent.start();

        String result = parent.convert(new Object());

        // When the child returns null the base implementation treats it as an empty string.
        String expected = BOLD + BLUE_FG + "" + DEFAULT;
        assertEquals("Null child output should be treated as empty and wrapped with colour codes",
                expected, result);
    }

    @Test
    public void convert_withoutChildConverter_returnsNull() {
        BoldBlueCompositeConverter<Object> parent = new BoldBlueCompositeConverter<>();
        parent.start();

        // No child converter has been set – the contract of CompositeConverter is to
        // return null in this situation.
        assertNull("convert() should return null when no child converter is configured",
                parent.convert(new Object()));
    }

    @Test
    public void transform_isAppliedCorrectly_viaReflection() throws Exception {
        BoldBlueCompositeConverter<Object> parent = new BoldBlueCompositeConverter<>();
        // Use reflection to call the protected transform method directly.
        java.lang.reflect.Method transformMethod =
                BoldBlueCompositeConverter.class.getSuperclass()
                        .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        // Normal payload
        String transformed = (String) transformMethod.invoke(parent, new Object(), "data");
        String expected = BOLD + BLUE_FG + "data" + DEFAULT;
        assertEquals("transform() should wrap the supplied string with colour codes",
                expected, transformed);
    }
}
