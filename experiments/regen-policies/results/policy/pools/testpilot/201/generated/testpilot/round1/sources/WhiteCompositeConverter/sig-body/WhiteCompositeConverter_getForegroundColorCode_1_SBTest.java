package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.WhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class WhiteCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an anonymous subclass that exposes the protected method
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<Object>() {
            @Override
            public String convert(Object event) {
                // Not needed for this test
                return null;
            }

            // Public wrapper to invoke the protected method
            public String invokeGetForegroundColorCode(Object event) {
                return super.getForegroundColorCode(event);
            }
        };

        // Use any dummy event; the implementation ignores it
        Object dummyEvent = new Object();

        // Call the wrapper and verify the returned ANSI code
        String result = converter.invokeGetForegroundColorCode(dummyEvent);
        assertEquals("The foreground color code should be the white ANSI code",
                ANSIConstants.WHITE_FG, result);
    }
}
