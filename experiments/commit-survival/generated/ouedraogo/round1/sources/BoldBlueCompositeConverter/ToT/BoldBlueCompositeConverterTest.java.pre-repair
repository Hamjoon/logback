package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BoldBlueCompositeConverterTest {

    /**
     * Helper converter that simply returns a constant string.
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
     * Exposes the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(BoldBlueCompositeConverter<Object> converter, Object event) throws Exception {
        Method m = BoldBlueCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    @Test
    public void testGetForegroundColorCodeReturnsBoldBlue() throws Exception {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, null);
        assertEquals("Foreground color code must be BOLD + BLUE_FG",
                ANSIConstants.BOLD + ANSIConstants.BLUE_FG, code);
    }

    @Test
    public void testConvertWrapsChildOutputWithColorCodes() {
        // Arrange
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);

        // Act
        String result = converter.convert(new Object());

        // Assert
        assertNotNull("Result must not be null when a child is present", result);
        // The result should start with the color code returned by the base class
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertTrue("Result should start with the ANSI bold‑blue prefix",
                result.startsWith(expectedPrefix));
        // The result should contain the child output
        assertTrue("Result should contain the child converter output",
                result.contains("payload"));
        // The color code should appear before the payload
        int prefixIdx = result.indexOf(expectedPrefix);
        int payloadIdx = result.indexOf("payload");
        assertTrue("Color code must appear before the payload",
                prefixIdx != -1 && payloadIdx != -1 && prefixIdx < payloadIdx);
    }

    @Test
    public void testConvertWithNullChildReturnsNull() {
        // Arrange
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        // No child converter is set

        // Act
        String result = converter.convert(new Object());

        // Assert
        assertNull("When no child converter is set, convert() should return null", result);
    }

    @Test
    public void testConvertWithNullEventDoesNotThrow() {
        // Arrange
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("test");
        converter.setChildConverter(child);

        // Act & Assert
        try {
            String result = converter.convert(null);
            assertNotNull("Result should be non‑null even when event is null", result);
            assertTrue("Result must contain the child output", result.contains("test"));
        } catch (Exception e) {
            fail("convert(null) should not throw an exception, but threw: " + e);
        }
    }
}
