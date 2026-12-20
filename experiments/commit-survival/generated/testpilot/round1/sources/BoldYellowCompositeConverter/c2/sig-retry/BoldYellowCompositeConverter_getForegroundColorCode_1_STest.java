package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldYellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldYellowCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a converter instance (event type is irrelevant for this method)
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test is in the same package)
        String actualCode = converter.getForegroundColorCode(null);

        // Assert: the returned ANSI code must be the concatenation of BOLD and the yellow foreground constant
        String expectedCode = ANSIConstants.BOLD + ANSIConstants.FG_YELLOW;
        assertEquals("The foreground color code should be bold yellow", expectedCode, actualCode);
    }
}
