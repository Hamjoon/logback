package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldYellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldYellowCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an instance of the converter (generic type is irrelevant for this test)
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // Invoke the protected method (accessible because the test is in the same package)
        String actual = converter.getForegroundColorCode(new Object());

        // Expected ANSI code for bold yellow (bold + yellow)
        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW;

        // Verify that the method returns the correct ANSI escape sequence
        assertEquals(expected, actual);
    }
}
