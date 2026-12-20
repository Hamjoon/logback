package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Simple concrete implementation of the abstract base class.
     * It records the event argument it receives so that we can assert that
     * {@link ForegroundCompositeConverterBase#transform(Object, String)} forwards
     * the correct event to {@link #getForegroundColorCode(Object)}.
     */
    private static class TestConverter extends ForegroundCompositeConverterBase<Object> {

        private final String colourCodeToReturn;
        private Object eventSeenByGetColourCode = null;

        TestConverter(String colourCodeToReturn) {
            this.colourCodeToReturn = colourCodeToReturn;
        }

        @Override
        protected String getForegroundColorCode(Object event) {
            // remember the event for later verification
            this.eventSeenByGetColourCode = event;
            return colourCodeToReturn;
        }

        Object getEventSeenByGetForegroundColorCode() {
            return eventSeenByGetColourCode;
        }
    }

    /**
     * Helper that builds the expected ANSI‑wrapped string using the constants
     * from {@link ANSIConstants}.  This mirrors the exact concatenation performed
     * in {@link ForegroundCompositeConverterBase#transform(Object, String)}.
     */
    private static String expectedAnsiWrapped(String colourCode, String payload) {
        // SET_DEFAULT_COLOR = ESC_START + RESET + DEFAULT_FG + ESC_END
        String setDefault = ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        return ANSIConstants.ESC_START
                + colourCode
                + ANSIConstants.ESC_END
                + payload
                + setDefault;
    }

    // -----------------------------------------------------------------------
    // Tests for the concrete implementation of the abstract method
    // -----------------------------------------------------------------------

    @Test
    public void getForegroundColorCode_returnsConfiguredCode() {
        String expectedCode = "31"; // typical ANSI code for red
        TestConverter converter = new TestConverter(expectedCode);

        // Direct call – the abstract method is now concrete
        String actual = converter.getForegroundColorCode(new Object());

        assertEquals("The concrete implementation should return the code supplied at construction",
                expectedCode, actual);
    }

    // -----------------------------------------------------------------------
    // Tests for the transform method – normal, edge and error scenarios
    // -----------------------------------------------------------------------

    @Test
    public void transform_nonNullEventAndNonNullInput_wrapsWithAnsiCodes() {
        String colourCode = "32"; // green
        String payload = "Hello world";

        TestConverter converter = new TestConverter(colourCode);
        Object event = new Object();

        String result = converter.transform(event, payload);

        assertThat("Result must contain the original payload unchanged",
                result, containsString(payload));
        assertEquals("Result must exactly match the expected ANSI sequence",
                expectedAnsiWrapped(colourCode, payload), result);
        assertSame("The event passed to transform must be forwarded to getForegroundColorCode",
                event, converter.getEventSeenByGetForegroundColorCode());
    }

    @Test
    public void transform_emptyStringPayload_isHandledCorrectly() {
        String colourCode = "33"; // yellow
        String payload = ""; // empty

        TestConverter converter = new TestConverter(colourCode);
        Object event = new Object();

        String result = converter.transform(event, payload);

        assertEquals("Even for an empty payload the surrounding ANSI codes must be present",
                expectedAnsiWrapped(colourCode, payload), result);
    }

    @Test
    public void transform_nullPayload_isConvertedToStringNull() {
        String colourCode = "34"; // blue
        String payload = null; // null payload

        TestConverter converter = new TestConverter(colourCode);
        Object event = new Object();

        String result = converter.transform(event, payload);

        // StringBuilder appends the literal "null" when given a null argument
        String expectedPayload = "null";
        assertEquals("Null payload should be rendered as the literal string \"null\"",
                expectedAnsiWrapped(colourCode, expectedPayload), result);
    }

    @Test
    public void transform_nullEvent_isPassedThroughToGetForegroundColorCode() {
        String colourCode = "35"; // magenta
        String payload = "msg";

        TestConverter converter = new TestConverter(colourCode);
        Object event = null;

        String result = converter.transform(event, payload);

        assertEquals(expectedAnsiWrapped(colourCode, payload), result);
        assertNull("The concrete implementation should receive a null event",
                converter.getEventSeenByGetForegroundColorCode());
    }

    @Test
    public void transform_foregroundCodeIsNull_resultsInLiteralNullInAnsiSequence() {
        // Simulate a subclass that, for some reason, returns null as the colour code
        TestConverter converter = new TestConverter(null);
        Object event = new Object();
        String payload = "data";

        String result = converter.transform(event, payload);

        // When colourCode is null, StringBuilder appends the literal "null"
        String expected = expectedAnsiWrapped("null", payload);
        assertEquals("When getForegroundColorCode returns null the string \"null\" should appear in the output",
                expected, result);
    }
}
