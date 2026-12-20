package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BlueCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that makes the protected {@code getForegroundColorCode}
     * method accessible for testing.
     */
    private static class TestBlueCompositeConverter extends BlueCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestBlueCompositeConverter converter = new TestBlueCompositeConverter();

        // The method should always return the ANSI blue foreground code,
        // regardless of the supplied event (including null).
        String resultWithNull = converter.callGetForegroundColorCode(null);
        String resultWithObject = converter.callGetForegroundColorCode(new Object());

        assertEquals("The foreground color code should be the ANSI blue constant",
                ANSIConstants.BLUE_FG, resultWithNull);
        assertEquals("The foreground color code should be the ANSI blue constant",
                ANSIConstants.BLUE_FG, resultWithObject);
    }
}
