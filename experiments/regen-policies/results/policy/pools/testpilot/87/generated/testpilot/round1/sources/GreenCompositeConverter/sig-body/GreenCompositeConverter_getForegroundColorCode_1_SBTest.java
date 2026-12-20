package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.GreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class GreenCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestGreenCompositeConverter extends GreenCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestGreenCompositeConverter converter = new TestGreenCompositeConverter();
        // The event is irrelevant for this implementation; passing null is fine.
        String result = converter.callGetForegroundColorCode(null);
        assertEquals("The foreground color code should be the ANSI green constant",
                ANSIConstants.GREEN_FG, result);
    }
}
