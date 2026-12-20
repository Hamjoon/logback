package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Simple concrete subclass used for testing the abstract base class.
     * The generic type is {@code String} and the foreground colour code is
     * the event string itself (or an empty string if the event is {@code null}).
     */
    private static class TestForegroundCompositeConverter extends ForegroundCompositeConverterBase<String> {
        @Override
        protected String getForegroundColorCode(String event) {
            // In a real implementation the event would be inspected to decide the colour.
            // For the test we simply return the event itself, treating {@code null} as empty.
            return event == null ? "" : event;
        }
    }

    /**
     * Helper method that builds the expected ANSI coloured string.
     *
     * @param colourCode the foreground colour code that should be inserted
     * @param message    the original message passed to {@code transform}
     * @return the fully coloured string as produced by {@code transform}
     */
    private String buildExpected(String colourCode, String message) {
        // The constants are defined in {@link ANSIConstants}.  They are simple string literals,
        // therefore we can safely reuse them here.
        String setDefault = ANSIConstants.ESC_START + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END;
        return ANSIConstants.ESC_START
                + (colourCode == null ? "null" : colourCode)
                + ANSIConstants.ESC_END
                + (message == null ? "null" : message)
                + setDefault;
    }

    // -------------------------------------------------------------------------
    //  Basic functionality tests for the protected {@code transform} method
    // -------------------------------------------------------------------------

    @Test
    public void transformAddsEscapeSequencesAndResetsColour() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String event = "31m";               // typical ANSI code for red foreground
        String message = "Hello world";

        String result = converter.transform(event, message);
        String expected = buildExpected(event, message);

        assertThat(result, is(expected));
    }

    @Test
    public void transformHandlesEmptyMessage() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String event = "32m";               // green foreground
        String message = "";                // empty payload

        String result = converter.transform(event, message);
        String expected = buildExpected(event, message);

        assertThat(result, is(expected));
    }

    @Test
    public void transformHandlesNullMessage() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String event = "33m";               // yellow foreground
        String message = null;              // null payload

        String result = converter.transform(event, message);
        String expected = buildExpected(event, message);

        assertThat(result, is(expected));
    }

    @Test
    public void transformHandlesNullEvent() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String event = null;                // null event – our concrete class returns empty string
        String message = "test";

        String result = converter.transform(event, message);
        // Our concrete implementation converts a null event to an empty string.
        String expected = buildExpected("", message);

        assertThat(result, is(expected));
    }

    @Test
    public void transformHandlesBothNullEventAndMessage() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String event = null;
        String message = null;

        String result = converter.transform(event, message);
        // Both null → empty colour code and the literal "null" for the message (StringBuilder behaviour)
        String expected = buildExpected("", message);

        assertThat(result, is(expected));
    }

    // -------------------------------------------------------------------------
    //  Tests that verify the contract of the abstract {@code getForegroundColorCode}
    // -------------------------------------------------------------------------

    @Test
    public void getForegroundColorCodeReturnsEventString() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String event = "34m"; // blue foreground

        // Directly call the concrete implementation to ensure it returns the same string.
        String colour = converter.getForegroundColorCode(event);
        assertThat(colour, is(event));
    }

    @Test
    public void getForegroundColorCodeReturnsEmptyStringForNullEvent() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();

        String colour = converter.getForegroundColorCode(null);
        assertThat(colour, is(""));
    }

    // -------------------------------------------------------------------------
    //  Edge‑case: ensure that a subclass can return a custom colour code that
    //  contains unexpected characters (e.g., embedded ESC sequences). The base
    //  class must not alter the string returned by {@code getForegroundColorCode}.
    // -------------------------------------------------------------------------

    private static class EvilForegroundCompositeConverter extends ForegroundCompositeConverterBase<String> {
        @Override
        protected String getForegroundColorCode(String event) {
            // Return a deliberately malformed colour code.
            return "\u001B[999m" + event;
        }
    }

    @Test
    public void transformPreservesMalformedColourCodeFromSubclass() {
        EvilForegroundCompositeConverter converter = new EvilForegroundCompositeConverter();
        String event = "35m"; // magenta
        String message = "payload";

        String result = converter.transform(event, message);
        String expected = buildExpected("\u001B[999m" + event, message);
        assertThat(result, is(expected));
    }
}
