package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldMagentaCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a converter instance. The generic type is irrelevant because the method
        // does not use the event argument.
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test class is in the same package)
        String result = converter.getForegroundColorCode(null);

        // Assert: the result must be the concatenation of the BOLD and MAGENTA foreground codes.
        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertEquals("Foreground color code should be BOLD + MAGENTA_FG", expected, result);
    }
}
