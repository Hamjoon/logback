package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldRedCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Create a converter instance (generic type is irrelevant for this test)
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // The method is protected, but we are in the same package, so we can call it directly.
        String actualCode = converter.getForegroundColorCode(null);

        // Expected ANSI code for bold red (bold + red)
        String expectedCode = ANSIConstants.BOLD + ANSIConstants.RED;

        // Verify that the returned code matches the expected ANSI sequence
        assertEquals("The foreground color code should be bold red", expectedCode, actualCode);
        // Additional sanity check: the code should not be empty or null
        assertNotNull("The returned code should not be null", actualCode);
        assertFalse("The returned code should not be empty", actualCode.isEmpty());
    }
}
