package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.RedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class RedCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // RedCompositeConverter is generic; the type parameter is irrelevant for this method.
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // The method does not use the event argument, so we can pass null.
        String result = converter.getForegroundColorCode(null);

        // Verify that the returned ANSI code matches the constant defined for red foreground.
        assertEquals("The foreground color code should be the RED ANSI constant",
                     ANSIConstants.RED_FG, result);
    }
}
