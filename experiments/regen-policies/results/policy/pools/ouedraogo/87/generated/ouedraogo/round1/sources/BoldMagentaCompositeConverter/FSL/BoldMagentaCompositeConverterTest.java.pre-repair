package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldMagentaCompositeConverterTest {

    /**
     * Helper converter that simply returns the string passed to it.
     */
    private static class EchoConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return String.valueOf(event);
        }
    }

    /**
     * Exposes the protected {@code getForegroundColorCode} method of
     * {@link BoldMagentaCompositeConverter} via reflection.
     */
    private String invokeGetForegroundColorCode(BoldMagentaCompositeConverter<Object> converter,
                                                Object event) throws Exception {
        Method m = BoldMagentaCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldMagenta() throws Exception {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        // The method is protected – use reflection to call it.
        String colorCode = invokeGetForegroundColorCode(converter, new Object());

        assertNotNull("Color code must not be null", colorCode);
        assertEquals("The color code must be the concatenation of BOLD and MAGENTA_FG",
                ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG,
                colorCode);
    }

    @Test
    public void testChildConverterIsInvoked_andResultIsWrappedInColorCodes() {
        // Arrange
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);

        Object event = "payload";

        // Act
        String result = converter.convert(event);

        // Assert
        assertNotNull("Result must not be null", result);
        // The result must contain the original payload.
        assertThat(result, containsString("payload"));
        // It must start with the expected ANSI color prefix.
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
        // The color prefix must appear before the payload.
        int prefixIdx = result.indexOf(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG);
        int payloadIdx = result.indexOf("payload");
        assertTrue("Color prefix should appear before the payload", prefixIdx != -1 && payloadIdx > prefixIdx);
    }

    @Test
    public void testSetAndGetChildConverter() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        EchoConverter child = new EchoConverter();

        // Initially there is no child.
        assertNull("Initially child converter should be null", converter.getChildConverter());

        converter.setChildConverter(child);
        assertSame("Getter must return the same instance that was set", child, converter.getChildConverter());
    }

    @Test
    public void testConvertWithNullChildReturnsNull() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        // No child converter is set.
        assertNull("convert should return null when there is no child converter", converter.convert("any"));
    }

    @Test
    public void testTransformIsInheritedAndUsesForegroundColor() throws Exception {
        // This test reaches the protected transform method via reflection.
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);

        Method transformMethod = BoldMagentaCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String transformed = (String) transformMethod.invoke(converter, "event", "inner");

        // The transformed string must start with the color code and end with the reset code
        // (reset code is defined in ANSIConstants as DEFAULT, but we only assert the prefix here).
        assertThat(transformed, startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
        assertThat(transformed, endsWith("inner"));
        // The length should be greater than the original string because of the prefix.
        assertTrue("Transformed string should be longer than the original", transformed.length() > "inner".length());
    }
}
