package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BlackCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing purposes.
     */
    private static class TestBlackCompositeConverter extends BlackCompositeConverter<Object> {
        @Override
        protected String getForegroundColorCode(Object event) {
            // Delegate to the superclass implementation.
            return super.getForegroundColorCode(event);
        }

        // Public wrapper to make the protected method callable from the test.
        public String invokeGetForegroundColorCode(Object event) {
            return getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestBlackCompositeConverter converter = new TestBlackCompositeConverter();

        // The method does not depend on the event, so we can pass null.
        String result = converter.invokeGetForegroundColorCode(null);

        // Verify that the returned ANSI code matches the constant for black foreground.
        assertEquals("The foreground color code should be the ANSI black code",
                ANSIConstants.BLACK_FG, result);
    }
}
