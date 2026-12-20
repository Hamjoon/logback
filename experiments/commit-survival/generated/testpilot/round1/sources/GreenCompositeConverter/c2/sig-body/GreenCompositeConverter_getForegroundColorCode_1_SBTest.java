package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class GreenCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestConverter extends GreenCompositeConverter<Object> {
        public String call(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();
        // The event is irrelevant for the implementation; passing null is fine.
        String result = converter.call(null);
        assertEquals("The foreground color code should be the ANSI green constant",
                ANSIConstants.GREEN_FG, result);
    }
}
