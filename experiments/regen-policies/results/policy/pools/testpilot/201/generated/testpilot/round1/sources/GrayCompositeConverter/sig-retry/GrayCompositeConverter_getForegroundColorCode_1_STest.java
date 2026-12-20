package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class GrayCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestConverter extends GrayCompositeConverter<Object> {
        String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        // The method should always return the ANSI gray foreground code,
        // regardless of the supplied event (including null).
        String resultWithEvent = converter.callGetForegroundColorCode(new Object());
        assertEquals(ANSIConstants.GRAY_FG, resultWithEvent);

        String resultWithNull = converter.callGetForegroundColorCode(null);
        assertEquals(ANSIConstants.GRAY_FG, resultWithNull);
    }
}
