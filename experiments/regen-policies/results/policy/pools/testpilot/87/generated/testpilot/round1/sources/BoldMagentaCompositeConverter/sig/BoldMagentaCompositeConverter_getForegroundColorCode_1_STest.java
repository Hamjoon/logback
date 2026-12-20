package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldMagentaCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Verify that {@code BoldMagentaCompositeConverter#getForegroundColorCode(Object)}
     * returns the ANSI escape sequence for bold magenta (i.e. {@code BOLD + MAGENTA}).
     */
    @Test
    public void testGetForegroundColorCode() {
        // Create a concrete instance that exposes the protected method via a public wrapper.
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<Object>() {
            public String exposeGetForegroundColorCode(Object event) {
                // The original method does not use the event, so we can safely pass null.
                return super.getForegroundColorCode(event);
            }
        };

        // Invoke the wrapper method.
        String result = converter.exposeGetForegroundColorCode(null);

        // Expected ANSI code for bold magenta.
        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA;

        // Assertions.
        assertNotNull("The color code should not be null", result);
        assertEquals("The foreground color code should be bold magenta", expected, result);
    }
}
