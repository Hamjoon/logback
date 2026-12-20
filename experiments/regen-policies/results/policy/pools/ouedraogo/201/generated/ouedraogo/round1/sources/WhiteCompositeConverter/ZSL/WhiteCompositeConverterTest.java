package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WhiteCompositeConverterTest {

    /**
     * Helper method to create a WhiteCompositeConverter instance with a simple child
     * converter that returns the supplied string.
     */
    private WhiteCompositeConverter<Object> createConverterWithChild(final String childOutput) {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // simple child converter that always returns the given string
        Converter<Object> child = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return childOutput;
            }

            @Override
            public void write(StringBuilder buf, Object event) {
                // not used in this test
            }
        };
        converter.setChildConverter(child);
        return converter;
    }

    /**
     * Verify that the protected method {@code getForegroundColorCode} returns the
     * correct ANSI constant for white foreground.
     */
    @Test
    public void testGetForegroundColorCode_returnsWhiteConstant() throws Exception {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // use reflection to access the protected method
        Method method = WhiteCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, new Object());

        assertEquals("Foreground color code should be the WHITE constant",
                ANSIConstants.WHITE_FG, result);
    }

    /**
     * Ensure that {@code convert} correctly wraps the child converter output with the
     * white ANSI escape sequence and resets the color afterwards.
     */
    @Test
    public void testConvertWrapsChildOutputWithWhiteAnsiCodes() {
        final String childMessage = "hello world";
        WhiteCompositeConverter<Object> converter = createConverterWithChild(childMessage);

        // No need to start the converter for this simple test; the base class does not
        // require a started state for the transform logic.
        String result = converter.convert(new Object());

        // Build the expected ANSI-wrapped string.
        String expected = ANSIConstants.ESC_START + ANSIConstants.WHITE_FG + ANSIConstants.ESC_END
                + childMessage
                + ANSIConstants.ESC_START + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END;

        assertEquals("The converted string should be wrapped with white ANSI codes", expected, result);
    }

    /**
     * When no child converter is attached, {@code convert} should return {@code null}
     * (the default behaviour of {@link CompositeConverter} when the child is missing).
     */
    @Test
    public void testConvertReturnsNullWhenNoChild() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // deliberately do NOT set a child converter
        String result = converter.convert(new Object());
        assertNull("convert() should return null when there is no child converter", result);
    }

    /**
     * Verify that the LifeCycle methods work as expected: after {@code start()} the
     * converter reports {@code isStarted() == true}, and after {@code stop()} it
     * reports {@code false}.
     */
    @Test
    public void testLifeCycleStartStop() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        assertFalse("Initially the converter should not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter should be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter should not be started", converter.isStarted());
    }

    /**
     * Verify that the {@code toString()} implementation (inherited from {@link CompositeConverter})
     * does not throw and returns a non‑null, non‑empty string containing the class name.
     */
    @Test
    public void testToStringImplementation() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString() should never return null", description);
        assertFalse("toString() should contain some content", description.trim().isEmpty());
        assertTrue("toString() should contain the simple class name",
                description.contains(WhiteCompositeConverter.class.getSimpleName()));
    }
}
