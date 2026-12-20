package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.WhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class WhiteCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that makes the protected {@code getForegroundColorCode}
     * method accessible for testing.
     */
    private static class TestConverter extends WhiteCompositeConverter<Object> {
        @Override
        public String convert(Object event) {
            // Not needed for this test
            return null;
        }

        /** Public wrapper that delegates to the protected method in the super‑class. */
        public String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Instantiate the test‑specific subclass
        TestConverter converter = new TestConverter();

        // Use any dummy event; the implementation ignores it
        Object dummyEvent = new Object();

        // Call the wrapper and verify the returned ANSI code
        String result = converter.invokeGetForegroundColorCode(dummyEvent);
        assertEquals("The foreground color code should be the white ANSI code",
                ANSIConstants.WHITE_FG, result);
    }
}
