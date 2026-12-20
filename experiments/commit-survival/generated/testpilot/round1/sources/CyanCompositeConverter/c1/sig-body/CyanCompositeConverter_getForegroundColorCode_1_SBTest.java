package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import ch.qos.logback.core.pattern.color.ANSIConstants;

/**
 * Test for {@link CyanCompositeConverter#getForegroundColorCode(Object)}.
 */
public class CyanCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestableCyanCompositeConverter extends CyanCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            // Call the protected implementation in the superclass.
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableCyanCompositeConverter converter = new TestableCyanCompositeConverter();
        // The method does not depend on the event, so we can pass null.
        String result = converter.getForegroundColorCode(null);
        assertEquals("The foreground color code should be the cyan ANSI constant",
                ANSIConstants.CYAN_FG, result);
    }
}
