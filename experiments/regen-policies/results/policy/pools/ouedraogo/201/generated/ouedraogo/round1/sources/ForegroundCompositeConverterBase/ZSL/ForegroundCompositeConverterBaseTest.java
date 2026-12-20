package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Simple concrete implementation used for testing. It returns a fixed foreground
     * colour code supplied at construction time and remembers the last event it
     * received so that we can verify that the abstract method is invoked with the
     * correct argument.
     */
    private static class TestForegroundConverter extends ForegroundCompositeConverterBase<String> {

        private final String colourCode;
        private String lastEvent;

        TestForegroundConverter(String colourCode) {
            this.colourCode = colourCode;
        }

        @Override
        protected String getForegroundColorCode(String event) {
            // remember the event for later assertions
            this.lastEvent = event;
            return colourCode;
        }

        String getLastEvent() {
            return lastEvent;
        }
    }

    /**
     * Helper that builds the expected result of {@code transform()}.
     */
    private static String expectedTransform(String colourCode, String message) {
        // SET_DEFAULT_COLOR = ESC_START + RESET + DEFAULT_FG + ESC_END
        String setDefault = ANSIConstants.ESC_START + ANSIConstants.RESET + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END;
        return ANSIConstants.ESC_START + colourCode + ANSIConstants.ESC_END + message + setDefault;
    }

    @Test
    public void testTransformWithRegularMessage() {
        String colour = "31"; // typical ANSI code for red foreground
        String message = "Hello world";

        TestForegroundConverter converter = new TestForegroundConverter(colour);
        String result = converter.transform("any-event", message);

        assertThat(result, is(expectedTransform(colour, message)));
        // ensure the concrete implementation received the event
        assertThat(converter.getLastEvent(), is("any-event"));
    }

    @Test
    public void testTransformWithEmptyMessage() {
        String colour = "32"; // green
        String message = "";

        TestForegroundConverter converter = new TestForegroundConverter(colour);
        String result = converter.transform("event-empty", message);

        assertThat(result, is(expectedTransform(colour, message)));
        assertThat(converter.getLastEvent(), is("event-empty"));
    }

    @Test
    public void testTransformWithNullMessage() {
        String colour = "33"; // yellow
        String message = null; // will be appended as the string "null"

        TestForegroundConverter converter = new TestForegroundConverter(colour);
        String result = converter.transform("event-null", message);

        // When a null is appended to a StringBuilder, the literal "null" is used.
        assertThat(result, is(expectedTransform(colour, "null")));
        assertThat(converter.getLastEvent(), is("event-null"));
    }

    @Test
    public void testSetDefaultColorConstantMatchesManualComposition() {
        // Verify that the private SET_DEFAULT_COLOR constant (indirectly) is
        // equivalent to the manual composition of its parts.
        String manual = ANSIConstants.ESC_START + ANSIConstants.RESET + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END;

        // We obtain the same value via a real transformation and compare only the tail part.
        TestForegroundConverter converter = new TestForegroundConverter("34");
        String result = converter.transform("any", "msg");

        // The suffix of the result after the original message should be the manual string.
        String suffix = result.substring(result.indexOf("msg") + "msg".length());
        assertThat(suffix, is(manual));
    }

    @Test
    public void testGetForegroundColorCodeReceivesCorrectEvent() {
        String colour = "35"; // magenta
        TestForegroundConverter converter = new TestForegroundConverter(colour);

        // invoke transform which internally calls getForegroundColorCode
        converter.transform("special-event", "payload");

        // verify that the stored event matches the one we passed
        assertEquals("special-event", converter.getLastEvent());
    }
}
