package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldBlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldBlueCompositeConverter_getForegroundColorCode_1_SBTest {

    // Helper subclass to expose the protected method for testing
    private static class TestConverter extends BoldBlueCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();
        // The method should ignore the event and always return BOLD + BLUE_FG
        String actual = converter.callGetForegroundColorCode(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertEquals("Foreground color code should be BOLD + BLUE_FG", expected, actual);
    }
}
