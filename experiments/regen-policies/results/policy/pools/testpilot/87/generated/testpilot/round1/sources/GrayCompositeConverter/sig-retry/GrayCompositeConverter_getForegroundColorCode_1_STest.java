package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.GrayCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class GrayCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * A thin wrapper that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestGrayCompositeConverter extends GrayCompositeConverter<Object> {
        String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestGrayCompositeConverter converter = new TestGrayCompositeConverter();

        // The method does not depend on the event, so we can pass any object (including null)
        String resultWithNull = converter.invokeGetForegroundColorCode(null);
        String resultWithObject = converter.invokeGetForegroundColorCode(new Object());

        // Verify that the returned ANSI code matches the constant defined for gray foreground.
        // In Logback gray is represented by the bright‑black ANSI code.
        assertEquals("Foreground color code should be the gray ANSI code",
                ANSIConstants.BLACK_FG_BRIGHT, resultWithNull);
        assertEquals("Foreground color code should be consistent for any event",
                ANSIConstants.BLACK_FG_BRIGHT, resultWithObject);
    }
}
