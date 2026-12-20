package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.GreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class GreenCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing purposes.
     */
    private static class TestGreenCompositeConverter extends GreenCompositeConverter<Object> {
        @Override
        public String convert(Object event) {
            // Not needed for this test.
            return null;
        }

        public String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestGreenCompositeConverter converter = new TestGreenCompositeConverter();
        // The method does not depend on the event, so we can pass null.
        String colorCode = converter.invokeGetForegroundColorCode(null);
        assertEquals("The foreground color code should be the ANSI green code",
                ANSIConstants.GREEN_FG, colorCode);
    }
}
