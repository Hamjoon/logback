package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BlueCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Subclass that exposes the protected {@code getForegroundColorCode} method
     * as a public method for testing purposes.
     */
    private static class TestBlueCompositeConverter extends BlueCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestBlueCompositeConverter converter = new TestBlueCompositeConverter();

        // The method does not depend on the event, so any object (or null) is fine.
        String resultWithObject = converter.callGetForegroundColorCode(new Object());
        String resultWithNull   = converter.callGetForegroundColorCode(null);

        assertEquals("The foreground color code should be the ANSI blue constant",
                     ANSIConstants.BLUE_FG, resultWithObject);
        assertEquals("The foreground color code should be the ANSI blue constant even for null event",
                     ANSIConstants.BLUE_FG, resultWithNull);
    }
}
