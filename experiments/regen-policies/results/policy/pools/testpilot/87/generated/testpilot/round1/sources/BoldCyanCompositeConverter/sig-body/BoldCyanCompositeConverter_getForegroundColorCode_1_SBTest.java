package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldCyanCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestConverter extends BoldCyanCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            // delegate to the protected implementation in the superclass
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        // The method does not use the event, so we can pass null.
        String result = converter.getForegroundColorCode(null);

        // Expected value is the concatenation of the BOLD and CYAN foreground ANSI codes.
        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;

        assertEquals("The foreground color code should be BOLD + CYAN_FG", expected, result);
    }
}
