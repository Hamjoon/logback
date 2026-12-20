package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BlueCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Helper subclass that makes the protected {@code getForegroundColorCode}
     * method visible for the test.
     */
    private static class TestableBlueCompositeConverter extends BlueCompositeConverter<Object> {
        String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();

        // The method does not depend on the event; passing {@code null} is sufficient.
        String result = converter.invokeGetForegroundColorCode(null);

        // According to Logback's implementation, blue foreground is ANSI code 34.
        assertEquals("34", result);
    }
}
