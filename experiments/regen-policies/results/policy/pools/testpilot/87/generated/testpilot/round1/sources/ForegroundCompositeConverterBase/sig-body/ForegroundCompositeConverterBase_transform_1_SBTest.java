package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ForegroundCompositeConverterBase_transform_1_SBTest {

    /**
     * A minimal concrete implementation of {@link ForegroundCompositeConverterBase}
     * that always returns a fixed ANSI foreground color code.
     */
    private static class TestConverter extends ForegroundCompositeConverterBase<Object> {
        @Override
        protected String getForegroundColorCode(Object event) {
            // Return the ANSI code for red foreground (31)
            return "31";
        }

        // The abstract start/stop methods of CompositeConverter are not used in this test,
        // but we need to provide a no‑op implementation to make the class concrete.
        @Override
        protected String transform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    @Test
    public void testTransform() {
        // Arrange
        TestConverter converter = new TestConverter();
        String input = "Hello, World!";

        // Act
        String result = converter.transform(null, input);

        // Assert
        String expected = ANSIConstants.ESC_START   // "\u001b["
                        + "31"                       // the colour code we forced
                        + ANSIConstants.ESC_END     // "m"
                        + input
                        + ANSIConstants.SET_DEFAULT_COLOR; // "\u001b[0m"

        assertEquals("The transformed string should contain the correct ANSI escape sequence",
                     expected, result);
    }
}
