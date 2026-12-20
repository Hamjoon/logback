package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldCyanCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Simple concrete subclass that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestConverter extends BoldCyanCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Create an instance of the concrete test subclass
        TestConverter converter = new TestConverter();

        // Invoke the exposed method (the event is irrelevant for this implementation)
        String actual = converter.exposeGetForegroundColorCode(new Object());

        // Expected value is the concatenation of BOLD and CYAN foreground codes
        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;

        assertEquals("The foreground color code should be BOLD + CYAN_FG", expected, actual);
    }
}
