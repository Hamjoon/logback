package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Simple concrete implementation of the abstract base class used for testing.
     * It returns a predefined colour code irrespective of the event.
     */
    private static class TestConverter extends ForegroundCompositeConverterBase<String> {

        private final String colourCode;

        TestConverter(String colourCode) {
            this.colourCode = colourCode;
        }

        @Override
        protected String getForegroundColorCode(String event) {
            // The implementation deliberately ignores the event – this is sufficient
            // for exercising the logic in {@link ForegroundCompositeConverterBase#transform}.
            return colourCode;
        }

        /**
         * Exposes the protected {@code transform} method for test code.
         */
        String invokeTransform(String event, String in) {
            return super.transform(event, in);
        }
    }

    /**
     * Helper that builds the expected string using the public ANSI constants.
     */
    private static String expected(String colourCode, String in) {
        StringBuilder sb = new StringBuilder();
        sb.append(ANSIConstants.ESC_START);
        sb.append(colourCode);
        sb.append(ANSIConstants.ESC_END);
        sb.append(in);
        sb.append(ANSIConstants.ESC_START)
          .append(ANSIConstants.RESET)
          .append(ANSIConstants.DEFAULT_FG)
          .append(ANSIConstants.ESC_END);
        return sb.toString();
    }

    @Test
    public void testTransformBasic() {
        String colour = "31";               // typical red foreground code
        String event = "anyEvent";
        String message = "Hello world";

        TestConverter converter = new TestConverter(colour);
        String result = converter.invokeTransform(event, message);

        assertEquals(expected(colour, message), result);
    }

    @Test
    public void testTransformEmptyInput() {
        String colour = "32";               // green
        String event = "event";
        String message = "";

        TestConverter converter = new TestConverter(colour);
        String result = converter.invokeTransform(event, message);

        assertEquals(expected(colour, message), result);
    }

    @Test
    public void testTransformNullInput() {
        String colour = "33";               // yellow
        String event = "event";
        String message = null;              // deliberately null

        TestConverter converter = new TestConverter(colour);
        String result = converter.invokeTransform(event, message);

        // StringBuilder.append(null) yields the literal "null"
        assertEquals(expected(colour, "null"), result);
    }

    @Test
    public void testTransformNullEvent() {
        String colour = "34";               // blue
        String event = null;                // null event should be tolerated by our implementation
        String message = "msg";

        TestConverter converter = new TestConverter(colour);
        String result = converter.invokeTransform(event, message);

        assertEquals(expected(colour, message), result);
    }

    @Test
    public void testTransformNullColourCode() {
        String colour = null;               // colour code itself is null
        String event = "event";
        String message = "test";

        TestConverter converter = new TestConverter(colour);
        String result = converter.invokeTransform(event, message);

        // The null colour code becomes the literal "null" in the output
        assertEquals(expected("null", message), result);
    }

    @Test
    public void testSetDefaultColorConstantStructure() {
        // Verify that the private constant SET_DEFAULT_COLOR is built from the public ANSI constants.
        // We cannot access the private field directly, but we can infer it through the transform output.
        String colour = "35";               // magenta
        String event = "e";
        String message = "x";

        TestConverter converter = new TestConverter(colour);
        String result = converter.invokeTransform(event, message);

        String expectedSuffix = new StringBuilder()
                .append(ANSIConstants.ESC_START)
                .append(ANSIConstants.RESET)
                .append(ANSIConstants.DEFAULT_FG)
                .append(ANSIConstants.ESC_END)
                .toString();

        assertTrue("Result should end with the default colour reset sequence",
                result.endsWith(expectedSuffix));
    }
}
