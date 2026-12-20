package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldGreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldGreenCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a converter instance (generic type is irrelevant for this test)
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test is in the same package)
        String actualCode = converter.getForegroundColorCode(null);

        // Assert: the returned ANSI code must be the bold modifier followed by the green foreground code
        String expectedCode = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        assertEquals("The foreground color code should be bold green", expectedCode, actualCode);
    }
}
