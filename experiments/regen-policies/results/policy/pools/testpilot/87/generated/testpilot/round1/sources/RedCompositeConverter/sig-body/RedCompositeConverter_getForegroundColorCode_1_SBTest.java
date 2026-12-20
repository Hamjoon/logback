package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.RedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class RedCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an anonymous concrete instance of the protected generic class
        RedCompositeConverter<Object> converter = new RedCompositeConverter<Object>() {
            // No additional behavior needed for this test
        };

        // The method is protected but accessible because the test resides in the same package
        String result = converter.getForegroundColorCode(null);

        // Verify that the returned ANSI code matches the constant defined for red foreground
        assertEquals("The foreground color code should be the RED ANSI constant",
                     ANSIConstants.RED_FG, result);
    }
}
