package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BoldRedCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // Create a concrete instance that exposes the protected method
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<Object>() {
            // expose the protected method for testing
            public String exposeGetForegroundColorCode(Object event) {
                return super.getForegroundColorCode(event);
            }
        };

        // The method should ignore the event and always return BOLD + RED_FG
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        String actual = converter.exposeGetForegroundColorCode(null);
        assertEquals("Foreground color code should be BOLD + RED_FG", expected, actual);
    }
}
