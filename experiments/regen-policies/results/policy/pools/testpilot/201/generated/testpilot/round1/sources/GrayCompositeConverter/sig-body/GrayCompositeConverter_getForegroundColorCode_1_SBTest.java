package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.ANSIConstants;
import ch.qos.logback.core.pattern.color.GrayCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class GrayCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestConverter extends GrayCompositeConverter<Object> {
        @Override
        public String convert(Object event) {
            // Not needed for this test
            return null;
        }

        /** Delegates to the protected method in the superclass. */
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        // The method does not depend on the event, so we can pass any object.
        String result = converter.exposeGetForegroundColorCode(new Object());

        // Expected value is the concatenation of the BOLD and BLACK foreground ANSI codes.
        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;

        assertEquals("The foreground color code should be BOLD + BLACK_FG", expected, result);
    }
}
