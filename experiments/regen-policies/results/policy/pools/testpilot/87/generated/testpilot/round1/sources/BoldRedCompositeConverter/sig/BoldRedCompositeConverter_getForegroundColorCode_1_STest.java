package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldRedCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // BoldRedCompositeConverter is generic; we can use a raw type for the test.
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // The method is protected, but we are in the same package, so it is accessible.
        String actual = converter.getForegroundColorCode(null);

        // Expected value is the concatenation of the bold and red ANSI codes.
        String expected = ANSIConstants.BOLD + ANSIConstants.RED;

        assertEquals("The foreground color code should be bold red", expected, actual);
        assertNotNull("The returned color code must not be null", actual);
        assertTrue("The returned code should contain the bold ANSI sequence",
                actual.contains(ANSIConstants.BOLD));
        assertTrue("The returned code should contain the red ANSI sequence",
                actual.contains(ANSIConstants.RED));
    }
}
