package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldRedCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // BoldRedCompositeConverter is generic; the event type is irrelevant for this method.
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // The method does not use the event, so we can pass null or any object.
        String resultWithNull = converter.getForegroundColorCode(null);
        String resultWithDummy = converter.getForegroundColorCode(new Object());

        // Expected ANSI code is the concatenation of BOLD and RED foreground constants.
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG;

        assertEquals("Foreground color code should be BOLD + RED_FG", expected, resultWithNull);
        assertEquals("Foreground color code should be consistent regardless of event", expected, resultWithDummy);
    }
}
