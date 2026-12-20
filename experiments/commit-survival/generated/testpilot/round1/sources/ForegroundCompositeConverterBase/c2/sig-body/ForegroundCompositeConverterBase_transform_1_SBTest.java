package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ForegroundCompositeConverterBase_transform_1_SBTest {

    @Test
    public void testTransform() {
        // Create a concrete instance of the abstract class, overriding the color code method.
        ForegroundCompositeConverterBase<Object> converter = new ForegroundCompositeConverterBase<Object>() {
            @Override
            protected String getForegroundColorCode(Object event) {
                // Return a deterministic ANSI color code for testing (e.g., red = 31)
                return "31";
            }
        };

        // Input string to be wrapped with ANSI color codes.
        String input = "Hello, World!";

        // Invoke the protected transform method (accessible because the test is in the same package).
        String actual = converter.transform(new Object(), input);

        // Build the expected result using the same constants the implementation uses.
        String expected = ANSIConstants.ESC_START
                        + "31"
                        + ANSIConstants.ESC_END
                        + input
                        + ANSIConstants.SET_DEFAULT_COLOR;

        // Verify that the transformation matches the expected ANSI‑wrapped string.
        assertEquals(expected, actual);
    }
}
