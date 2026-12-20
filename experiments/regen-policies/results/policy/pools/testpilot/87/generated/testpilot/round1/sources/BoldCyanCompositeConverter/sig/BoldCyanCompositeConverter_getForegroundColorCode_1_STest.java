package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldCyanCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create an instance of the converter. The generic type is irrelevant for this test.
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test resides in the same package).
        String result = converter.getForegroundColorCode(null); // event is not used in the implementation

        // Assert: the result must be the concatenation of the bold modifier and the cyan foreground code.
        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertEquals("The foreground color code should be bold cyan", expected, result);

        // Additional sanity checks: ensure it does not match other color codes.
        assertNotEquals("Should not be bold red", ANSIConstants.BOLD + ANSIConstants.RED_FG, result);
        assertNotEquals("Should not be plain cyan", ANSIConstants.CYAN_FG, result);
    }
}
