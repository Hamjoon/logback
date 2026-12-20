package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class GrayCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an anonymous subclass that exposes the protected method
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<Object>() {
            public String callGetForegroundColorCode(Object event) {
                return super.getForegroundColorCode(event);
            }
        };

        // The method should always return the ANSI gray foreground code,
        // regardless of the supplied event (including null).
        String resultWithEvent = converter.callGetForegroundColorCode(new Object());
        assertEquals(ANSIConstants.GRAY_FG, resultWithEvent);

        String resultWithNull = converter.callGetForegroundColorCode(null);
        assertEquals(ANSIConstants.GRAY_FG, resultWithNull);
    }
}
