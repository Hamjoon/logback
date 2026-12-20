package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;

import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import static org.junit.Assert.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Simple concrete implementation of {@link ForegroundCompositeConverterBase}
     * that returns a constant color code or a code derived from the event.
     */
    private static class ConstantColorConverter extends ForegroundCompositeConverterBase<String> {
        private final String codeToReturn;
        private String receivedEvent; // captures the event passed to getForegroundColorCode

        ConstantColorConverter(String codeToReturn) {
            this.codeToReturn = codeToReturn;
        }

        @Override
        protected String getForegroundColorCode(String event) {
            // capture the event for verification in tests
            this.receivedEvent = event;
            return codeToReturn;
        }

        String getReceivedEvent() {
            return receivedEvent;
        }
    }

    /**
     * Concrete implementation that builds the color code from the event
     * (event is expected to be a numeric string representing an ANSI color code).
     */
    private static class EventBasedColorConverter extends ForegroundCompositeConverterBase<String> {
        private String receivedEvent;

        @Override
        protected String getForegroundColorCode(String event) {
            this.receivedEvent = event;
            // If the event is null, return an empty string (simulating a missing code)
            return event == null ? "" : event;
        }

        String getReceivedEvent() {
            return receivedEvent;
        }
    }

    /**
     * Verify that {@code transform} builds the expected ANSI‑colored string
     * when a normal (non‑null) input is supplied.
     */
    @Test
    public void testTransformAddsAnsiCodes() {
        // arrange
        String expectedColorCode = "31"; // red foreground
        ConstantColorConverter converter = new ConstantColorConverter(expectedColorCode);
        String event = "anyEvent";
        String input = "Hello world";

        // act
        String result = converter.transform(event, input);

        // assert
        String expected = ESC_START + expectedColorCode + ESC_END
                        + input
                        + ESC_START + RESET + DEFAULT_FG + ESC_END;
        assertEquals("The transformed string should contain the correct ANSI prefix, the input and the reset suffix.", expected, result);
        // also verify that the event reached the abstract method
        assertEquals(event, converter.getReceivedEvent());
    }

    /**
     * Verify that a {@code null} input string is handled gracefully.
     * {@code StringBuilder.append(null)} appends the literal "null".
     */
    @Test
    public void testTransformWithNullInput() {
        // arrange
        ConstantColorConverter converter = new ConstantColorConverter("32"); // green
        String event = "event";
        String input = null;

        // act
        String result = converter.transform(event, input);

        // assert
        String expected = ESC_START + "32" + ESC_END
                        + "null"
                        + ESC_START + RESET + DEFAULT_FG + ESC_END;
        assertEquals(expected, result);
        assertEquals(event, converter.getReceivedEvent());
    }

    /**
     * Verify that an empty input string does not break the format.
     */
    @Test
    public void testTransformWithEmptyInput() {
        // arrange
        ConstantColorConverter converter = new ConstantColorConverter("33"); // yellow
        String event = "ev";
        String input = "";

        // act
        String result = converter.transform(event, input);

        // assert
        String expected = ESC_START + "33" + ESC_END
                        + ""
                        + ESC_START + RESET + DEFAULT_FG + ESC_END;
        assertEquals(expected, result);
        assertEquals(event, converter.getReceivedEvent());
    }

    /**
     * Verify that the concrete implementation receives the exact event object
     * and can base the colour code on it.
     */
    @Test
    public void testEventBasedColorCodeIsUsed() {
        // arrange
        EventBasedColorConverter converter = new EventBasedColorConverter();
        String event = "34"; // blue foreground code
        String input = "msg";

        // act
        String result = converter.transform(event, input);

        // assert
        String expected = ESC_START + event + ESC_END
                        + input
                        + ESC_START + RESET + DEFAULT_FG + ESC_END;
        assertEquals(expected, result);
        assertEquals(event, converter.getReceivedEvent());
    }

    /**
     * Verify behaviour when {@code getForegroundColorCode} returns an empty string.
     * The surrounding ESC sequences should still be present.
     */
    @Test
    public void testTransformWhenColorCodeIsEmpty() {
        // arrange
        ConstantColorConverter converter = new ConstantColorConverter("");
        String event = "any";
        String input = "data";

        // act
        String result = converter.transform(event, input);

        // assert
        String expected = ESC_START + "" + ESC_END
                        + input
                        + ESC_START + RESET + DEFAULT_FG + ESC_END;
        assertEquals(expected, result);
    }

    /**
     * Verify that the static constant used for resetting the colour is correctly
     * composed from the ANSI constants.
     */
    @Test
    public void testSetDefaultColorConstantComposition() throws Exception {
        // Use reflection to read the private static field
        java.lang.reflect.Field field = ForegroundCompositeConverterBase.class.getDeclaredField("SET_DEFAULT_COLOR");
        field.setAccessible(true);
        String setDefaultColor = (String) field.get(null);
        String expected = ESC_START + RESET + DEFAULT_FG + ESC_END;
        assertEquals("SET_DEFAULT_COLOR must be ESC_START + RESET + DEFAULT_FG + ESC_END", expected, setDefaultColor);
    }
}
