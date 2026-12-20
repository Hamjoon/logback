package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class GreenCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * A thin wrapper around {@link GreenCompositeConverter} that exposes the
     * protected {@code getForegroundColorCode} method for testing.
     */
    private static class TestableGreenCompositeConverter extends GreenCompositeConverter<Object> {
        String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableGreenCompositeConverter converter = new TestableGreenCompositeConverter();

        // The event is not used by the implementation, so any object (including null) is fine.
        String result = converter.callGetForegroundColorCode(new Object());

        // According to Logback's ANSI constants, the green foreground code is "32".
        assertEquals("32", result);
    }
}
