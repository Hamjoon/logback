package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.YellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class YellowCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method as public for testing purposes.
     */
    private static class TestableYellowCompositeConverter extends YellowCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            // Delegate to the protected implementation in the superclass
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableYellowCompositeConverter converter = new TestableYellowCompositeConverter();

        // The method does not depend on the event, so we can pass null
        String colorCode = converter.getForegroundColorCode(null);

        assertEquals("The foreground color code should be the ANSI yellow constant",
                ANSIConstants.YELLOW_FG, colorCode);
    }
}
