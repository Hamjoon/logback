package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldGreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldGreenCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an anonymous subclass that exposes the protected method
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<Object>() {
            public String invoke(Object event) {
                // Call the protected method from the subclass
                return super.getForegroundColorCode(event);
            }
        };

        // The event object is irrelevant for this converter; we can pass null or any object
        Object dummyEvent = new Object();
        String actual = converter.invoke(dummyEvent);

        // Expected value is the concatenation of the BOLD and GREEN foreground ANSI codes
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;

        assertEquals("The foreground color code should be BOLD + GREEN_FG", expected, actual);
    }
}
