package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BlueCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method as public for testing purposes.
     */
    private static class TestableBlueCompositeConverter extends BlueCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            // Delegate to the protected implementation in the superclass
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();
        // The method does not depend on the event, so we can pass null
        String result = converter.getForegroundColorCode(null);
        assertEquals("The foreground color code should be the ANSI blue constant",
                ANSIConstants.BLUE_FG, result);
    }
}
