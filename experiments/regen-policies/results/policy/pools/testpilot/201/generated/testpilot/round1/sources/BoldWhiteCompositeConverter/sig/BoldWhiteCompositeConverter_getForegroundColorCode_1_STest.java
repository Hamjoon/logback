package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldWhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldWhiteCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // BoldWhiteCompositeConverter does not depend on the event, so we can pass null.
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();

        // The expected ANSI code is the concatenation of the bold attribute and the white foreground.
        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;

        // Invoke the protected method (accessible because the test is in the same package).
        String actual = converter.getForegroundColorCode(null);

        // Verify that the returned code matches the expected ANSI sequence.
        assertEquals("The foreground color code should be bold white", expected, actual);
    }
}
