package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link BoldRedCompositeConverter}.
 *
 * The tests exercise:
 * <ul>
 *   <li>the concrete implementation of {@code getForegroundColorCode}</li>
 *   <li>the interaction with a child {@link Converter}</li>
 *   <li>the protected {@code transform} method (via reflection)</li>
 *   <li>basic {@link LifeCycle} behaviour inherited from {@link DynamicConverter}</li>
 * </ul>
 *
 * No external mocking frameworks are used – all required objects are instantiated
 * directly from the public API of the library.
 */
public class BoldRedCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a constant string.
     */
    private static class ConstantConverter extends Converter<Object> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * Sub‑class that exposes the protected {@code transform} method for testing.
     */
    private static class TestableBoldRedCompositeConverter extends BoldRedCompositeConverter<Object> {
        @Override
        public String transform(Object event, String in) {
            // delegate to the original protected implementation
            return super.transform(event, in);
        }
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldRed() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        // The method is protected; we invoke it via reflection.
        try {
            Method method = ForegroundCompositeConverterBase.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            method.setAccessible(true);
            String code = (String) method.invoke(converter, new Object());
            assertEquals("Foreground color code must be BOLD + RED_FG",
                    ANSIConstants.BOLD + ANSIConstants.RED_FG, code);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testConvert_wrapsChildOutputWithAnsiCodes() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // The result must contain the ANSI bold‑red prefix and the original payload.
        assertNotNull("Result must not be null when a child converter is present", result);
        assertTrue("Result should start with the bold‑red prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));
        assertTrue("Result should contain the child payload", result.contains("payload"));
        // Most implementations reset attributes after the payload; we only assert that the payload
        // appears at the end of the coloured part.
        assertTrue("Result should end with the child payload (ignoring possible reset suffix)",
                result.endsWith("payload"));
    }

    @Test
    public void testConvert_returnsNullWhenNoChild() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        // Explicitly ensure no child is set.
        converter.setChildConverter(null);

        String result = converter.convert(new Object());

        // The contract of CompositeConverter is to return null when there is no child.
        assertNull("When no child converter is set, convert() should return null", result);
    }

    @Test
    public void testTransformMethod_behaviour() throws Exception {
        TestableBoldRedCompositeConverter converter = new TestableBoldRedCompositeConverter();

        // Simulate a normal payload that would have been produced by a child converter.
        String payload = "inner text";

        // Directly invoke the protected transform method.
        String transformed = converter.transform(new Object(), payload);

        // The transformed string must be wrapped with the colour codes.
        assertNotNull(transformed);
        assertTrue(transformed.startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));
        assertTrue(transformed.contains(payload));
        // The payload should be the last visible characters before any possible reset code.
        assertTrue(transformed.endsWith(payload));
    }

    @Test
    public void testLifeCycle_startStop_isStarted() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // By default a newly created converter is not started.
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Start the component and verify the state.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the component and verify the state again.
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void testChildConverterAccessors() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("test");
        converter.setChildConverter(child);

        assertSame("getChildConverter should return the same instance that was set",
                child, converter.getChildConverter());
    }
}
