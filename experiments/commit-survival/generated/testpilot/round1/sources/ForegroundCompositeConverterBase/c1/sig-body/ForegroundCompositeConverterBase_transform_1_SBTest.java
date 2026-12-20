package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ForegroundCompositeConverterBase_transform_1_SBTest {

    // Simple concrete implementation of the abstract class to expose the protected transform method.
    private static class TestConverter extends ForegroundCompositeConverterBase<Object> {
        @Override
        protected String getForegroundColorCode(Object event) {
            // Return a known ANSI color code (red foreground) for deterministic testing.
            return "31";
        }

        // Expose the protected method for the test.
        @Override
        public String transform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    @Test
    public void testTransform() {
        // Arrange
        TestConverter converter = new TestConverter();
        String input = "sample message";

        // Act
        String actual = converter.transform(null, input);

        // Assert
        String expected = ANSIConstants.ESC_START   // "\u001b["
                        + "31"                     // the colour code returned by getForegroundColorCode
                        + ANSIConstants.ESC_END   // "m"
                        + input
                        + ANSIConstants.SET_DEFAULT_COLOR; // "\u001b[0m"

        assertEquals("The transformed string should wrap the input with the correct ANSI colour codes",
                     expected, actual);
    }
}
