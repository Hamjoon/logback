package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldCyanCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an anonymous subclass that exposes the protected method
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<Object>() {
            public String exposeGetForegroundColorCode(Object event) {
                return super.getForegroundColorCode(event);
            }
        };

        // Invoke the method (the event is irrelevant for this implementation)
        String actual = converter.exposeGetForegroundColorCode(new Object());

        // Expected value is the concatenation of BOLD and CYAN foreground codes
        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;

        assertEquals("The foreground color code should be BOLD + CYAN_FG", expected, actual);
    }
}
