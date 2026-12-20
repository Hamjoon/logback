package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BoldRedCompositeConverterTest {

    /**
     * Helper to invoke the protected {@code transform} method via reflection.
     */
    private String invokeTransform(BoldRedCompositeConverter<String> converter, String event, String input) throws Exception {
        Method transformMethod = BoldRedCompositeConverter.class.getSuperclass()
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);
        // The method is defined in ForegroundCompositeConverterBase, but we can invoke it on the concrete subclass instance.
        return (String) transformMethod.invoke(converter, event, input);
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldRed() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        // The method is protected; the test class resides in the same package, so we can call it directly.
        String colourCode = converter.getForegroundColorCode(null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.RED_FG, colourCode);
    }

    @Test
    public void testTransformWrapsNonEmptyString() throws Exception {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        String input = "payload";
        String result = invokeTransform(converter, null, input);
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + input + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }

    @Test
    public void testTransformWrapsEmptyString() throws Exception {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        String input = "";
        String result = invokeTransform(converter, null, input);
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + input + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }

    @Test
    public void testTransformHandlesNullInputGracefully() throws Exception {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        String result = invokeTransform(converter, null, null);
        // The contract of the base class is to treat a null child output as an empty string.
        // Therefore we expect only the colour codes with an empty payload.
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }

    @Test
    public void testLifecycleStartStop() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        // Initially not started
        assertFalse(converter.isStarted());

        // Start the component
        converter.start();
        assertTrue(converter.isStarted());

        // Stop the component
        converter.stop();
        assertFalse(converter.isStarted());
    }
}
