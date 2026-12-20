package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.GrayCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class GrayCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // GrayCompositeConverter is generic; we can use Object as the type argument.
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();

        // The method does not depend on the event, so we can pass any object (including null).
        String resultWithNull = converter.getForegroundColorCode(null);
        String resultWithObject = converter.getForegroundColorCode(new Object());

        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;

        // Verify that the returned color code matches the expected constant.
        assertEquals("Foreground color code should be BOLD + BLACK_FG", expected, resultWithNull);
        assertEquals("Foreground color code should be consistent for any event", expected, resultWithObject);
    }
}
