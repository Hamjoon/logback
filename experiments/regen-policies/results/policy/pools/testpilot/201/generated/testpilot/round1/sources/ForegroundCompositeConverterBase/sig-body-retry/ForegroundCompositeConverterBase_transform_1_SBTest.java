package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class ForegroundCompositeConverterBase_transform_1_SBTest {

    @Test
    public void testTransform() {
        // Arrange: create a concrete instance of the abstract class
        ForegroundCompositeConverterBase<Object> converter = new ForegroundCompositeConverterBase<Object>() {
            @Override
            protected String getForegroundColorCode(Object event) {
                // Return a known ANSI color code (red)
                return "31";
            }
        };

        Object dummyEvent = new Object();
        String input = "sampleMessage";

        // Act: invoke the protected transform method (accessible because test is in the same package)
        String actual = converter.transform(dummyEvent, input);

        // Assert: verify the output matches the expected ANSI‑wrapped string
        String expected = ANSIConstants.ESC_START
                        + "31"
                        + ANSIConstants.ESC_END
                        + input
                        // reset to default foreground colour (use the constants that are guaranteed to exist)
                        + ANSIConstants.ESC_START
                        + ANSIConstants.DEFAULT_FG_COLOR
                        + ANSIConstants.ESC_END;

        assertEquals(expected, actual);
    }
}
