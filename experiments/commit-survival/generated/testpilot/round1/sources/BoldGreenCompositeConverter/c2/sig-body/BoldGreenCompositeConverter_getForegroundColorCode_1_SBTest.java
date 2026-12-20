package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldGreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldGreenCompositeConverter_getForegroundColorCode_1_SBTest {

    // A concrete subclass that exposes the protected method for testing
    private static class TestConverter extends BoldGreenCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            // delegate to the protected implementation in the superclass
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        // The method should ignore the event and always return BOLD + GREEN_FG
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;

        // Test with a null event
        assertEquals("Foreground color code should be BOLD + GREEN_FG for null event",
                expected, converter.getForegroundColorCode(null));

        // Test with a non‑null dummy event
        Object dummyEvent = new Object();
        assertEquals("Foreground color code should be BOLD + GREEN_FG for any event",
                expected, converter.getForegroundColorCode(dummyEvent));
    }
}
