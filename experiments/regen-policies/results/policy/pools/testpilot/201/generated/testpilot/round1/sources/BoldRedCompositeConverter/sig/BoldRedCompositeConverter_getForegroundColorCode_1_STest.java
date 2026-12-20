package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldRedCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create an instance of the converter.
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test is in the same package).
        String actualCode = converter.getForegroundColorCode(null);

        // Assert: the returned ANSI code should be the bold modifier followed by the red foreground code.
        String expectedCode = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertEquals("The foreground color code should be bold red", expectedCode, actualCode);
    }
}
