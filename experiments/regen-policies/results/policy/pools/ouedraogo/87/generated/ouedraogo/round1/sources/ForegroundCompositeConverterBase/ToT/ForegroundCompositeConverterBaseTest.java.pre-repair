package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Simple concrete implementation of the abstract base class.
     * It always returns the ANSI colour code "31" (red) and records the
     * last event it received so that we can assert that the event is
     * correctly forwarded to {@code getForegroundColorCode}.
     */
    private static class TestForegroundCompositeConverter extends ForegroundCompositeConverterBase<Object> {
        private Object lastEvent;

        @Override
        protected String getForegroundColorCode(Object event) {
            this.lastEvent = event;
            // Return a fixed colour code (red)
            return "31";
        }

        /** Expose the protected {@code transform} method for testing. */
        public String apply(Object event, String in) {
            return super.transform(event, in);
        }

        public Object getLastEvent() {
            return lastEvent;
        }
    }

    @Test
    public void testTransformWithNormalInput() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String input = "Hello World";

        String result = converter.apply(new Object(), input);

        // Build the expected string using the same constants the class uses
        String expected = ANSIConstants.ESC_START
                + "31"                         // colour code supplied by the subclass
                + ANSIConstants.ESC_END
                + input
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertEquals("The transformed string should wrap the input with the colour codes and reset sequence",
                expected, result);
    }

    @Test
    public void testTransformWithEmptyInput() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String input = "";

        String result = converter.apply(new Object(), input);

        String expected = ANSIConstants.ESC_START
                + "31"
                + ANSIConstants.ESC_END
                + input
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertEquals("Empty input should still be surrounded by the colour codes", expected, result);
    }

    @Test
    public void testTransformWithNullInput() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String input = null;

        String result = converter.apply(new Object(), input);

        String expected = ANSIConstants.ESC_START
                + "31"
                + ANSIConstants.ESC_END
                + String.valueOf(input)   // StringBuilder appends "null" when argument is null
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertEquals("Null input should be converted to the literal \"null\" inside the output", expected, result);
    }

    @Test
    public void testForegroundColorCodeIsCalledWithCorrectEvent() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        Object myEvent = new Object();

        converter.apply(myEvent, "sample");
        assertSame("The event passed to transform must be forwarded to getForegroundColorCode",
                myEvent, converter.getLastEvent());
    }

    @Test
    public void testSetDefaultColorConstantStructure() {
        // Verify that the class‑level constant is built exactly as described in the source.
        String expected = ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        // Use reflection to read the private static field
        try {
            java.lang.reflect.Field field = ForegroundCompositeConverterBase.class
                    .getDeclaredField("SET_DEFAULT_COLOR");
            field.setAccessible(true);
            String actual = (String) field.get(null);
            assertEquals("SET_DEFAULT_COLOR must be ESC_START + RESET + DEFAULT_FG + ESC_END",
                    expected, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access SET_DEFAULT_COLOR field: " + e.getMessage());
        }
    }
}
