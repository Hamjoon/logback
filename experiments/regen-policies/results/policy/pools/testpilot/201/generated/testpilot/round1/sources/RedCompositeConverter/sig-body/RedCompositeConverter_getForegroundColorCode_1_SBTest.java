package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.RedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class RedCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestRedCompositeConverter extends RedCompositeConverter<Object> {
        @Override
        public String transform(Object event) {
            // Not needed for this test.
            return null;
        }

        /** Public wrapper to invoke the protected method. */
        public String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestRedCompositeConverter converter = new TestRedCompositeConverter();
        // The method does not depend on the event, so we can pass null.
        String result = converter.invokeGetForegroundColorCode(null);
        assertEquals("The foreground color code should be the RED ANSI code",
                ANSIConstants.RED_FG, result);
    }
}
