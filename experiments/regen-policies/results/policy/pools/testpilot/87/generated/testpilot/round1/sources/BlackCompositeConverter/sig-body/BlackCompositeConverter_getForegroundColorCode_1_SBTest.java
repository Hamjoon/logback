package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BlackCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an anonymous subclass that exposes the protected method
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<Object>() {
            public String exposeGetForegroundColorCode(Object event) {
                return super.getForegroundColorCode(event);
            }
        };

        // The method does not use the event, so we can pass null or any object
        String result = converter.exposeGetForegroundColorCode(null);

        // Verify that the returned ANSI code matches the expected constant
        assertEquals(ANSIConstants.BLACK_FG, result);
    }
}
