package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Simple concrete implementation of the abstract base class.
     * It records how many times {@code getForegroundColorCode} is invoked
     * and returns a deterministic colour code based on the supplied event.
     */
    private static class TestForegroundConverter extends ForegroundCompositeConverterBase<String> {

        private int invocationCount = 0;

        @Override
        protected String getForegroundColorCode(String event) {
            invocationCount++;
            // Return a colour code that varies with the event content for verification.
            return event == null ? "NULL_CODE" : "CODE_FOR_" + event;
        }

        int getInvocationCount() {
            return invocationCount;
        }
    }

    @Test
    public void testTransformWithNormalInput() {
        TestForegroundConverter converter = new TestForegroundConverter();
        String event = "EVENT";
        String input = "hello world";

        String result = converter.transform(event, input);

        // Build the expected string manually using the same constants used by the class.
        String expected = ANSIConstants.ESC_START
                + "CODE_FOR_" + event
                + ANSIConstants.ESC_END
                + input
                + ForegroundCompositeConverterBase.SET_DEFAULT_COLOR;

        assertEquals("The transformed string should contain the correct ANSI sequences and the original message",
                expected, result);
    }

    @Test
    public void testTransformWithEmptyInput() {
        TestForegroundConverter converter = new TestForegroundConverter();
        String event = "EMPTY";
        String input = "";

        String result = converter.transform(event, input);

        String expected = ANSIConstants.ESC_START
                + "CODE_FOR_" + event
                + ANSIConstants.ESC_END
                + input
                + ForegroundCompositeConverterBase.SET_DEFAULT_COLOR;

        assertEquals("Empty input should be preserved between the colour start and reset sequences",
                expected, result);
    }

    @Test
    public void testTransformWithNullInput() {
        TestForegroundConverter converter = new TestForegroundConverter();
        String event = "NULL_IN";
        String input = null;

        String result = converter.transform(event, input);

        // When a null string is appended to a StringBuilder, the literal "null" is added.
        String expected = ANSIConstants.ESC_START
                + "CODE_FOR_" + event
                + ANSIConstants.ESC_END
                + "null"
                + ForegroundCompositeConverterBase.SET_DEFAULT_COLOR;

        assertEquals("Null input should be converted to the literal \"null\" within the output",
                expected, result);
    }

    @Test
    public void testTransformWithNullEvent() {
        TestForegroundConverter converter = new TestForegroundConverter();
        String event = null;
        String input = "payload";

        String result = converter.transform(event, input);

        String expected = ANSIConstants.ESC_START
                + "NULL_CODE"
                + ANSIConstants.ESC_END
                + input
                + ForegroundCompositeConverterBase.SET_DEFAULT_COLOR;

        assertEquals("When the event is null the colour code supplied by the subclass must be used",
                expected, result);
    }

    @Test
    public void testGetForegroundColorCodeIsCalledExactlyOnce() {
        TestForegroundConverter converter = new TestForegroundConverter();
        String event = "SINGLE_CALL";
        String input = "msg";

        // Before calling transform, the count must be zero.
        assertEquals(0, converter.getInvocationCount());

        converter.transform(event, input);

        // After a single transform call, the subclass method should have been invoked once.
        assertEquals(1, converter.getInvocationCount());
    }

    @Test
    public void testSetDefaultColorConstantComposition() {
        // Verify that the constant is built from the individual ANSI parts.
        String expected = ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertEquals("SET_DEFAULT_COLOR must be composed of ESC_START, RESET, DEFAULT_FG and ESC_END",
                expected, ForegroundCompositeConverterBase.SET_DEFAULT_COLOR);
    }
}
