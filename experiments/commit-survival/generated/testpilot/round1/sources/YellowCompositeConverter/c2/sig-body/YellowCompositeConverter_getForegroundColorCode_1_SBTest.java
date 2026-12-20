package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.YellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class YellowCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // YellowCompositeConverter is generic; the event type is irrelevant for this method.
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // The method does not use the event argument, so we can pass null or any object.
        String result = converter.getForegroundColorCode(null);

        // Verify that the returned ANSI code matches the constant defined for yellow foreground.
        assertEquals(ANSIConstants.YELLOW_FG, result);
    }
}
