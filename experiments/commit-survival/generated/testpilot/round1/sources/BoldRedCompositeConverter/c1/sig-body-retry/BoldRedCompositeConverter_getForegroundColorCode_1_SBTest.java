package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BoldRedCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Simple concrete subclass that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestBoldRedCompositeConverter extends BoldRedCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Create an instance of the concrete test subclass
        TestBoldRedCompositeConverter converter = new TestBoldRedCompositeConverter();

        // The method should ignore the event and always return BOLD + RED_FG
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        String actual = converter.exposeGetForegroundColorCode(null);
        assertEquals("Foreground color code should be BOLD + RED_FG", expected, actual);
    }
}
