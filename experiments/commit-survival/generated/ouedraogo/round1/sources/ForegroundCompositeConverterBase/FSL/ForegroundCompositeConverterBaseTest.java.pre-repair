package ch.qos.logback.core.pattern.color;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.junit.Test;

/**
 * Unit tests for {@link ForegroundCompositeConverterBase}.
 *
 * The tests use a concrete subclass defined inside the test class
 * because {@code ForegroundCompositeConverterBase} is abstract.
 *
 * The tests verify that the {@code transform} method builds the expected
 * ANSI escape sequence using the constants from {@link ANSIConstants}
 * and the colour code supplied by the concrete implementation of
 * {@code getForegroundColorCode}.
 *
 * The tests also cover edge‑cases such as {@code null} and empty input
 * strings.
 */
public class ForegroundCompositeConverterBaseTest {

    /**
     * Simple concrete implementation that returns a constant colour code.
     */
    private static class RedForegroundConverter extends ForegroundCompositeConverterBase<Object> {
        @Override
        protected String getForegroundColorCode(Object event) {
            // Use the RED foreground constant from ANSIConstants
            return RED_FG;
        }

        /** Expose the protected {@code transform} method for testing. */
        public String invokeTransform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    /**
     * Concrete implementation that returns a colour code derived from the event.
     * The event is expected to be a {@link String} and the colour code is the
     * event itself (e.g. "31" for red). This allows us to verify that the event
     * argument is passed through correctly.
     */
    private static class DynamicForegroundConverter extends ForegroundCompositeConverterBase<String> {
        @Override
        protected String getForegroundColorCode(String event) {
            // Return the event string directly; tests will pass a known colour code.
            return event;
        }

        public String invokeTransform(String event, String in) {
            return super.transform(event, in);
        }
    }

    /**
     * Verify that the constant {@code SET_DEFAULT_COLOR} is built from the
     * expected ANSI parts.
     */
    @Test
    public void testSetDefaultColorConstant() {
        String expected = ESC_START + RESET + DEFAULT_FG + ESC_END;
        // Use reflection to read the private static field.
        try {
            java.lang.reflect.Field field = ForegroundCompositeConverterBase.class
                    .getDeclaredField("SET_DEFAULT_COLOR");
            field.setAccessible(true);
            String actual = (String) field.get(null);
            assertEquals("SET_DEFAULT_COLOR does not match expected composition",
                    expected, actual);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /**
     * Basic happy‑path test: non‑null input string, known colour (RED).
     */
    @Test
    public void testTransformWithNormalInput() {
        RedForegroundConverter converter = new RedForegroundConverter();
        String input = "Hello World";
        String result = converter.invokeTransform(new Object(), input);

        // Expected format: ESC_START + RED_FG + ESC_END + input + SET_DEFAULT_COLOR
        String expectedPrefix = ESC_START + RED_FG + ESC_END;
        String expectedSuffix = ESC_START + RESET + DEFAULT_FG + ESC_END;

        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, endsWith(expectedSuffix));
        assertThat(result, containsString(input));
        // The whole string length should be the sum of its parts
        int expectedLength = expectedPrefix.length() + input.length() + expectedSuffix.length();
        assertEquals(expectedLength, result.length());
    }

    /**
     * Verify that a {@code null} input string is handled gracefully.
     * {@code StringBuilder.append(null)} appends the literal string "null".
     */
    @Test
    public void testTransformWithNullInputString() {
        RedForegroundConverter converter = new RedForegroundConverter();
        String result = converter.invokeTransform(new Object(), null);

        String expectedPrefix = ESC_START + RED_FG + ESC_END;
        String expectedSuffix = ESC_START + RESET + DEFAULT_FG + ESC_END;
        String expectedMiddle = "null";

        assertEquals(expectedPrefix + expectedMiddle + expectedSuffix, result);
    }

    /**
     * Verify that an empty input string results in only the surrounding ANSI codes.
     */
    @Test
    public void testTransformWithEmptyInput() {
        RedForegroundConverter converter = new RedForegroundConverter();
        String result = converter.invokeTransform(new Object(), "");

        String expected = ESC_START + RED_FG + ESC_END + "" + ESC_START + RESET + DEFAULT_FG + ESC_END;
        assertEquals(expected, result);
    }

    /**
     * Test that the colour code can be supplied dynamically via the event
     * argument. We pass the ANSI code for green (GREEN_FG) as the event.
     */
    @Test
    public void testTransformWithDynamicColorFromEvent() {
        DynamicForegroundConverter converter = new DynamicForegroundConverter();

        String eventColorCode = GREEN_FG; // use a constant from ANSIConstants
        String input = "payload";

        String result = converter.invokeTransform(eventColorCode, input);

        String expectedPrefix = ESC_START + GREEN_FG + ESC_END;
        String expectedSuffix = ESC_START + RESET + DEFAULT_FG + ESC_END;

        assertThat(result, is(equalTo(expectedPrefix + input + expectedSuffix)));
    }

    /**
     * Ensure that the implementation correctly forwards the event object
     * to {@code getForegroundColorCode}. The subclass records the received
     * event in a field which we can assert after the call.
     */
    @Test
    public void testEventIsPassedToGetForegroundColorCode() {
        class RecordingConverter extends ForegroundCompositeConverterBase<Integer> {
            Integer recordedEvent = null;

            @Override
            protected String getForegroundColorCode(Integer event) {
                recordedEvent = event;
                // Return a dummy colour code
                return "99";
            }

            public String invokeTransform(Integer event, String in) {
                return super.transform(event, in);
            }
        }

        RecordingConverter converter = new RecordingConverter();
        Integer event = 42;
        String input = "test";

        String result = converter.invokeTransform(event, input);

        // Verify that the event received by getForegroundColorCode matches the one we passed.
        assertEquals(event, converter.recordedEvent);

        // Verify the resulting string contains the dummy colour code.
        String expectedPrefix = ESC_START + "99" + ESC_END;
        String expectedSuffix = ESC_START + RESET + DEFAULT_FG + ESC_END;
        assertEquals(expectedPrefix + input + expectedSuffix, result);
    }
}
