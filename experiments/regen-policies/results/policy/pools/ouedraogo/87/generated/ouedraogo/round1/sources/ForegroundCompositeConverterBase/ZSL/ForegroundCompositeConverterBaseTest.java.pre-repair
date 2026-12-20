package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Simple concrete implementation of the abstract base class.
     * It records the last event received so that we can assert that the
     * {@code getForegroundColorCode} method is invoked with the correct argument.
     */
    private static class DummyForegroundConverter extends ForegroundCompositeConverterBase<String> {

        // the colour code we want to use for the test
        private final String colourCode;

        // stores the last event passed to getForegroundColorCode()
        private String lastEvent;

        DummyForegroundConverter(String colourCode) {
            this.colourCode = colourCode;
        }

        @Override
        protected String getForegroundColorCode(String event) {
            // remember the event for verification
            this.lastEvent = event;
            return colourCode;
        }

        /**
         * Exposes the protected {@code transform} method so the test can call it directly.
         */
        public String exposeTransform(String event, String in) {
            return super.transform(event, in);
        }

        public String getLastEvent() {
            return lastEvent;
        }
    }

    /**
     * Helper method to build the expected default‑reset suffix used by the base class.
     */
    private static String expectedDefaultSuffix() {
        return ANSIConstants.ESC_START + ANSIConstants.RESET + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END;
    }

    @Test
    public void testTransform_WithNormalInput_ShouldWrapWithAnsiCodes() {
        // GIVEN
        String colourCode = ANSIConstants.RED_FG; // any valid colour code
        DummyForegroundConverter converter = new DummyForegroundConverter(colourCode);
        String event = "someEvent";
        String input = "Hello World";

        // WHEN
        String result = converter.exposeTransform(event, input);

        // THEN
        String expected = new StringBuilder()
                .append(ANSIConstants.ESC_START)
                .append(colourCode)
                .append(ANSIConstants.ESC_END)
                .append(input)
                .append(expectedDefaultSuffix())
                .toString();

        assertThat(result, is(expected));
        // also verify that getForegroundColorCode received the correct event object
        assertThat(converter.getLastEvent(), sameInstance(event));
    }

    @Test
    public void testTransform_WithEmptyInput_ShouldStillAddColourAndReset() {
        // GIVEN
        String colourCode = ANSIConstants.GREEN_FG;
        DummyForegroundConverter converter = new DummyForegroundConverter(colourCode);
        String event = "eventForEmptyInput";
        String input = "";

        // WHEN
        String result = converter.exposeTransform(event, input);

        // THEN
        String expected = new StringBuilder()
                .append(ANSIConstants.ESC_START)
                .append(colourCode)
                .append(ANSIConstants.ESC_END)
                .append(input) // empty string
                .append(expectedDefaultSuffix())
                .toString();

        assertThat(result, is(expected));
        assertThat(converter.getLastEvent(), sameInstance(event));
    }

    @Test
    public void testTransform_WithNullEvent_ShouldPassNullToSubclassMethod() {
        // GIVEN
        String colourCode = ANSIConstants.BLUE_FG;
        DummyForegroundConverter converter = new DummyForegroundConverter(colourCode);
        String input = "payload";

        // WHEN
        String result = converter.exposeTransform(null, input);

        // THEN
        // The colour code is still used even though the event is null
        String expected = new StringBuilder()
                .append(ANSIConstants.ESC_START)
                .append(colourCode)
                .append(ANSIConstants.ESC_END)
                .append(input)
                .append(expectedDefaultSuffix())
                .toString();

        assertThat(result, is(expected));
        // The subclass must have received a null reference
        assertNull(converter.getLastEvent());
    }

    @Test
    public void testTransform_IsIdempotentAcrossMultipleCalls() {
        // GIVEN
        String colourCode = ANSIConstants.MAGENTA_FG;
        DummyForegroundConverter converter = new DummyForegroundConverter(colourCode);
        String event = "repeatedEvent";
        String input = "repeat";

        // WHEN & THEN – call transform several times and verify each result is identical
        for (int i = 0; i < 5; i++) {
            String result = converter.exposeTransform(event, input);
            String expected = new StringBuilder()
                    .append(ANSIConstants.ESC_START)
                    .append(colourCode)
                    .append(ANSIConstants.ESC_END)
                    .append(input)
                    .append(expectedDefaultSuffix())
                    .toString();

            assertThat("Iteration " + i + " produced unexpected string", result, is(expected));
            assertThat(converter.getLastEvent(), sameInstance(event));
        }
    }

    @Test
    public void testTransform_WithEmptyColourCode_ShouldStillInsertEscSequences() {
        // GIVEN – a subclass that deliberately returns an empty colour code
        DummyForegroundConverter converter = new DummyForegroundConverter("");
        String event = "eventEmptyColour";
        String input = "text";

        // WHEN
        String result = converter.exposeTransform(event, input);

        // THEN – we expect ESC_START + ESC_END (no colour) followed by the payload and the default reset suffix
        String expected = new StringBuilder()
                .append(ANSIConstants.ESC_START)
                .append("")                     // empty colour code
                .append(ANSIConstants.ESC_END)
                .append(input)
                .append(expectedDefaultSuffix())
                .toString();

        assertThat(result, is(expected));
        assertThat(converter.getLastEvent(), sameInstance(event));
    }
}
