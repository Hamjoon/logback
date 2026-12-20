package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldCyanCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create an instance of the converter (type parameter is irrelevant for this test)
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test is in the same package)
        String actualCode = converter.getForegroundColorCode(null);

        // Assert: the returned ANSI code should be the concatenation of BOLD and CYAN foreground codes
        String expectedCode = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertEquals("The foreground color code should be bold cyan", expectedCode, actualCode);
        assertNotNull("The returned code must not be null", actualCode);
        assertFalse("The returned code should not be empty", actualCode.isEmpty());
    }
}
