package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldCyanCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an instance of the converter (generic type is irrelevant for this test)
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        // The protected method is accessible because the test resides in the same package
        String actualCode = converter.getForegroundColorCode(null);

        // Expected ANSI code: bold + cyan foreground
        String expectedCode = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;

        assertEquals("The foreground color code should be bold cyan", expectedCode, actualCode);
    }
}
