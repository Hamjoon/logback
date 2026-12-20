package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Simple concrete implementation of the abstract {@link ForegroundCompositeConverterBase}
     * that returns the event string itself as the foreground colour code.
     */
    private static class SimpleStringColorConverter extends ForegroundCompositeConverterBase<String> {
        @Override
        protected String getForegroundColorCode(String event) {
            // In this test the event *is* the colour code.
            return event;
        }
    }

    /**
     * Concrete implementation that decides the colour code based on the event value.
     * Used to verify that {@code transform} really delegates to {@code getForegroundColorCode}.
     */
    private static class ConditionalColorConverter extends ForegroundCompositeConverterBase<String> {
        @Override
        protected String getForegroundColorCode(String event) {
            if ("error".equalsIgnoreCase(event)) {
                return ANSIConstants.RED_FG;
            } else if ("warn".equalsIgnoreCase(event)) {
                return ANSIConstants.YELLOW_FG;
            } else {
                return ANSIConstants.DEFAULT_FG;
            }
        }
    }

    @Test
    public void testTransformWithNormalInput() {
        SimpleStringColorConverter converter = new SimpleStringColorConverter();

        String colourCode = ANSIConstants.GREEN_FG; // any valid colour code
        String input = "Hello World";

        String expected = ANSIConstants.ESC_START
                + colourCode
                + ANSIConstants.ESC_END
                + input
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        String actual = converter.transform(colourCode, input);
        assertEquals("Transform should wrap input with the supplied colour code and reset sequence", expected, actual);
    }

    @Test
    public void testTransformWithEmptyInput() {
        SimpleStringColorConverter converter = new SimpleStringColorConverter();

        String colourCode = ANSIConstants.BLUE_FG;
        String input = "";

        String expected = ANSIConstants.ESC_START
                + colourCode
                + ANSIConstants.ESC_END
                + input
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        String actual = converter.transform(colourCode, input);
        assertEquals("Transform should correctly handle an empty input string", expected, actual);
    }

    @Test
    public void testTransformWithNullInputThrowsNPE() {
        SimpleStringColorConverter converter = new SimpleStringColorConverter();

        String colourCode = ANSIConstants.MAGENTA_FG;
        String input = null;

        try {
            converter.transform(colourCode, input);
            fail("Expected NullPointerException when input string is null");
        } catch (NullPointerException e) {
            // Expected – StringBuilder.append(String) throws NPE for null argument
        }
    }

    @Test
    public void testConditionalColorSelection() {
        ConditionalColorConverter converter = new ConditionalColorConverter();

        // Event "error" should result in RED colour code
        String actualError = converter.transform("error", "msg");
        String expectedError = ANSIConstants.ESC_START
                + ANSIConstants.RED_FG
                + ANSIConstants.ESC_END
                + "msg"
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;
        assertEquals("Error level should use RED foreground colour", expectedError, actualError);

        // Event "warn" should result in YELLOW colour code
        String actualWarn = converter.transform("warn", "msg");
        String expectedWarn = ANSIConstants.ESC_START
                + ANSIConstants.YELLOW_FG
                + ANSIConstants.ESC_END
                + "msg"
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;
        assertEquals("Warn level should use YELLOW foreground colour", expectedWarn, actualWarn);

        // Any other event should fall back to DEFAULT foreground colour
        String actualInfo = converter.transform("info", "msg");
        String expectedInfo = ANSIConstants.ESC_START
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END
                + "msg"
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;
        assertEquals("Unrecognised level should use DEFAULT foreground colour", expectedInfo, actualInfo);
    }

    @Test
    public void testSetDefaultColorConstantStructure() {
        // Verify that the private SET_DEFAULT_COLOR constant is built from the public constants.
        // We cannot access the private field directly, but we can infer its value from the
        // output of the transform method when the input string is empty.
        SimpleStringColorConverter converter = new SimpleStringColorConverter();

        String colourCode = ANSIConstants.CYAN_FG;
        String input = "";

        String result = converter.transform(colourCode, input);

        // The suffix after the payload (which is empty) must be exactly the default reset sequence.
        String expectedSuffix = ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertTrue("Result should end with the default reset sequence",
                result.endsWith(expectedSuffix));
    }
}
