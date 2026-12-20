package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.GrayCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class GrayCompositeConverterTest {

    /**
     * Helper converter that simply returns a constant string.
     */
    private static class ConstantConverter<E> extends Converter<E> {
        private final String constant;

        ConstantConverter(String constant) {
            this.constant = constant;
        }

        @Override
        public String convert(E event) {
            return constant;
        }
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the
     * expected ANSI sequence (BOLD + BLACK_FG).
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();

        // The method is protected – use reflection to make it accessible.
        Method method = GrayCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, "any-event");

        assertEquals("Foreground color code must be BOLD + BLACK_FG",
                ANSIConstants.BOLD + ANSIConstants.BLACK_FG, result);
    }

    /**
     * The {@code convert} method should wrap the child converter's output with the
     * gray colour code (BOLD + BLACK_FG) and then append the reset code (DEFAULT_FG).
     * We assert the prefix, the presence of the original payload and the suffix.
     */
    @Test
    public void testConvertWrapsWithGrayAnsiCodes() {
        // child that returns a known payload
        ConstantConverter<String> child = new ConstantConverter<>("payload");

        GrayCompositeConverter<String> grayConverter = new GrayCompositeConverter<>();
        grayConverter.setChildConverter(child);
        grayConverter.start(); // LifeCycle start

        String result = grayConverter.convert("event");

        // Expected prefix and suffix (suffix is defined in the base class; we only know it ends with DEFAULT_FG)
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_FG; // most implementations use DEFAULT_FG as the reset

        assertNotNull("Result must not be null", result);
        assertTrue("Result must start with the gray prefix", result.startsWith(expectedPrefix));
        assertTrue("Result must contain the original payload", result.contains("payload"));
        assertTrue("Result must end with the reset suffix", result.endsWith(expectedSuffix));
    }

    /**
     * When the child converter returns {@code null}, the composite should still
     * return only the colour codes without throwing a NullPointerException.
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        ConstantConverter<String> childReturningNull = new ConstantConverter<>(null);

        GrayCompositeConverter<String> grayConverter = new GrayCompositeConverter<>();
        grayConverter.setChildConverter(childReturningNull);
        grayConverter.start();

        String result = grayConverter.convert("event");

        // Prefix must be present; payload is null, so only the reset suffix should follow.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_FG;

        assertNotNull("Result must not be null even when child returns null", result);
        assertTrue("Result must start with the gray prefix", result.startsWith(expectedPrefix));
        assertTrue("Result must end with the reset suffix", result.endsWith(expectedSuffix));
        // Between prefix and suffix there should be nothing (empty string)
        String middle = result.substring(expectedPrefix.length(),
                result.length() - expectedSuffix.length());
        assertEquals("Middle part should be empty when child returns null", "", middle);
    }

    /**
     * The converter must correctly report its lifecycle state.
     */
    @Test
    public void testLifecycle() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it must not be started", converter.isStarted());
    }

    /**
     * Verify that {@code toString()} returns a non‑null descriptive string.
     */
    @Test
    public void testToStringNotNull() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString() must never return null", description);
        // The description should contain the class name for easier debugging
        assertTrue("toString() should contain the simple class name",
                description.contains("GrayCompositeConverter"));
    }

    /**
     * Ensure that the converter gracefully handles a missing child converter.
     * According to the contract of {@code CompositeConverter}, when no child is set,
     * {@code convert} should return an empty string (or at least not throw).
     */
    @Test
    public void testConvertWithoutChild() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        converter.start();

        String result = converter.convert("event");
        assertNotNull("Result must not be null even when no child is set", result);
        // With no child, only the colour codes (prefix + suffix) are expected.
        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG + ANSIConstants.DEFAULT_FG;
        assertEquals("When no child is present, only the colour codes should be emitted",
                expected, result);
    }
}
