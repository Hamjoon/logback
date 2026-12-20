package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BoldMagentaCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Concrete subclass that makes the protected {@code getForegroundColorCode}
     * method publicly accessible for testing.
     */
    private static class TestConverter extends BoldMagentaCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            // The original implementation does not use the event argument.
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Verify that {@code BoldMagentaCompositeConverter#getForegroundColorCode(Object)}
     * returns the ANSI escape sequence for bold magenta (i.e. {@code BOLD + MAGENTA}).
     */
    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        // Invoke the wrapper method.
        String result = converter.exposeGetForegroundColorCode(null);

        // Expected ANSI code for bold magenta.
        // Use the literal magenta escape sequence to avoid dependence on a missing constant.
        String expected = ANSIConstants.BOLD + "\u001b[35m";

        // Assertions.
        assertNotNull("The color code should not be null", result);
        assertEquals("The foreground color code should be bold magenta", expected, result);
    }
}
