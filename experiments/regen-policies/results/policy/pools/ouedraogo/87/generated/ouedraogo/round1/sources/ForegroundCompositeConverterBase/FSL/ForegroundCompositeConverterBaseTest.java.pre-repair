package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Minimal concrete implementation that simply returns the supplied event
     * string as the foreground colour code. This allows us to verify that the
     * {@code transform} method concatenates the colour code exactly as expected.
     */
    private static class DummyConverter extends ForegroundCompositeConverterBase<String> {
        @Override
        protected String getForegroundColorCode(String event) {
            // Return the event itself – the tests control this value.
            return event;
        }
    }

    @Test
    public void transform_includesEscapeSequences_andResetsToDefault() {
        DummyConverter converter = new DummyConverter();

        String eventColor = "31";               // typical ANSI code for red foreground
        String payload   = "Hello World";

        String result = converter.transform(eventColor, payload);

        // Build the expected string manually using the public constants.
        String expected = ANSIConstants.ESC_START
                        + eventColor
                        + ANSIConstants.ESC_END
                        + payload
                        + ANSIConstants.ESC_START
                        + ANSIConstants.RESET
                        + ANSIConstants.DEFAULT_FG
                        + ANSIConstants.ESC_END;

        assertEquals("The transformed string should wrap the payload with the correct ANSI codes",
                     expected, result);
    }

    @Test
    public void transform_handlesEmptyInputString() {
        DummyConverter converter = new DummyConverter();

        String eventColor = "32"; // green
        String payload = "";      // empty payload

        String result = converter.transform(eventColor, payload);

        String expected = ANSIConstants.ESC_START
                        + eventColor
                        + ANSIConstants.ESC_END
                        + payload
                        + ANSIConstants.ESC_START
                        + ANSIConstants.RESET
                        + ANSIConstants.DEFAULT_FG
                        + ANSIConstants.ESC_END;

        assertEquals("Empty payload should still be surrounded by the colour codes",
                     expected, result);
    }

    @Test
    public void transform_propagatesNullEventColorCode() {
        DummyConverter converter = new DummyConverter();

        String eventColor = null; // simulate a subclass that returns null
        String payload = "test";

        String result = converter.transform(eventColor, payload);

        // When a null colour code is appended, StringBuilder inserts the string "null".
        String expected = ANSIConstants.ESC_START
                        + "null"
                        + ANSIConstants.ESC_END
                        + payload
                        + ANSIConstants.ESC_START
                        + ANSIConstants.RESET
                        + ANSIConstants.DEFAULT_FG
                        + ANSIConstants.ESC_END;

        assertEquals("Null colour code should be rendered as the literal \"null\"",
                     expected, result);
    }

    @Test
    public void transform_propagatesNullInputString() {
        DummyConverter converter = new DummyConverter();

        String eventColor = "33"; // yellow
        String payload = null;    // null payload

        String result = converter.transform(eventColor, payload);

        // StringBuilder appends the literal "null" when a null reference is given.
        String expected = ANSIConstants.ESC_START
                        + eventColor
                        + ANSIConstants.ESC_END
                        + "null"
                        + ANSIConstants.ESC_START
                        + ANSIConstants.RESET
                        + ANSIConstants.DEFAULT_FG
                        + ANSIConstants.ESC_END;

        assertEquals("Null payload should be rendered as the literal \"null\"",
                     expected, result);
    }

    @Test
    public void setDefaultColorConstantIsBuiltCorrectly() throws Exception {
        // Use reflection to obtain the private static field SET_DEFAULT_COLOR.
        java.lang.reflect.Field field = ForegroundCompositeConverterBase.class
                .getDeclaredField("SET_DEFAULT_COLOR");
        field.setAccessible(true);
        String setDefault = (String) field.get(null);

        String expected = ANSIConstants.ESC_START
                        + ANSIConstants.RESET
                        + ANSIConstants.DEFAULT_FG
                        + ANSIConstants.ESC_END;

        assertEquals("SET_DEFAULT_COLOR should be composed of ESC_START + RESET + DEFAULT_FG + ESC_END",
                     expected, setDefault);
    }
}
