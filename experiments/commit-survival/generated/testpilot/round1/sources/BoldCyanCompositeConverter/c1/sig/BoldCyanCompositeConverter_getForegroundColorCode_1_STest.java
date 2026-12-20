package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldCyanCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an instance of the converter (type parameter is irrelevant for this test)
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        // Invoke the protected method (accessible because the test is in the same package)
        String actualCode = converter.getForegroundColorCode(null);

        // Expected ANSI code for bold cyan (bold + cyan foreground)
        String expectedCode = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;

        // Verify that the method returns the correct ANSI escape sequence
        assertEquals("The foreground color code should be bold cyan", expectedCode, actualCode);
    }
}
