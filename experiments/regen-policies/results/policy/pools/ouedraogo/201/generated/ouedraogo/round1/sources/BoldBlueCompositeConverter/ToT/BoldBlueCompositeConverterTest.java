package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldBlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BoldBlueCompositeConverterTest {

    /**
     * Helper that invokes the protected {@code getForegroundColorCode} method
     * on a {@code BoldBlueCompositeConverter} instance via reflection.
     *
     * @param converter the converter instance
     * @param event the event to pass (may be {@code null})
     * @return the colour code string returned by the method
     * @throws Exception if reflection fails
     */
    private static String invokeGetForegroundColorCode(BoldBlueCompositeConverter<?> converter, Object event) throws Exception {
        Method m = BoldBlueCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    @Test
    public void testGetForegroundColorCode_ReturnsBoldBlue() throws Exception {
        // Arrange
        BoldBlueCompositeConverter<String> converter = new BoldBlueCompositeConverter<>();

        // Act
        String colourCode = invokeGetForegroundColorCode(converter, "any event");

        // Assert
        assertEquals("The colour code should be BOLD + BLUE_FG", 
                     ANSIConstants.BOLD + ANSIConstants.BLUE_FG, colourCode);
    }

    @Test
    public void testGetForegroundColorCode_WithNullEvent() throws Exception {
        // Arrange
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // Act
        String colourCode = invokeGetForegroundColorCode(converter, null);

        // Assert
        // The method does not use the event, so null is acceptable.
        assertEquals("Even with a null event the colour code must be BOLD + BLUE_FG",
                     ANSIConstants.BOLD + ANSIConstants.BLUE_FG, colourCode);
    }

    @Test
    public void testGetForegroundColorCode_WithDifferentEventTypes() throws Exception {
        // Arrange
        BoldBlueCompositeConverter<Integer> intConverter = new BoldBlueCompositeConverter<>();
        BoldBlueCompositeConverter<String>  strConverter = new BoldBlueCompositeConverter<>();

        // Act
        String intColour = invokeGetForegroundColorCode(intConverter, 123);
        String strColour = invokeGetForegroundColorCode(strConverter, "test");

        // Assert
        // The implementation is independent of the generic type or the actual value.
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertEquals("Integer event should yield the same colour code", expected, intColour);
        assertEquals("String event should yield the same colour code", expected, strColour);
    }
}
