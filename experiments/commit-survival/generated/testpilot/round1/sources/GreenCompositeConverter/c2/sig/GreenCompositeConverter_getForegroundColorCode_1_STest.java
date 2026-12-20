package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class GreenCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Helper subclass that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestableGreenCompositeConverter extends GreenCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableGreenCompositeConverter converter = new TestableGreenCompositeConverter();

        // The method does not depend on the event, so we can pass null.
        String result = converter.callGetForegroundColorCode(null);

        // According to Logback's AnsiConstants, the green foreground code is "32".
        assertEquals("32", result);
    }
}
