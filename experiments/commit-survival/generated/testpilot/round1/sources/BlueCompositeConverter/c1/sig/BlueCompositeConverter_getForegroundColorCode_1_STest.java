package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import ch.qos.logback.core.pattern.color.AnsiConstants;

/**
 * Test for {@link BlueCompositeConverter#getForegroundColorCode(Object)}.
 */
public class BlueCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Simple concrete subclass that exposes the protected method for testing.
     */
    private static class TestBlueCompositeConverter extends BlueCompositeConverter<Object> {
        String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestBlueCompositeConverter converter = new TestBlueCompositeConverter();

        // The method does not depend on the event, so we can pass null.
        String result = converter.callGetForegroundColorCode(null);

        // Expected ANSI code for blue foreground.
        String expected = AnsiConstants.BLUE_FG;

        assertNotNull("The returned color code should not be null", result);
        assertEquals("The blue foreground color code should match AnsiConstants.BLUE_FG", expected, result);
        // Additionally verify that the result follows the typical ANSI escape pattern.
        assertTrue("Result should start with ESC character", result.startsWith("\u001b["));
        assertTrue("Result should end with 'm'", result.endsWith("m"));
    }
}
