package ch.qos.logback.core.pattern.color;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * JUnit‑4 test suite for {@link ForegroundCompositeConverterBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal behaviour of the protected {@code transform} method</li>
 *   <li>edge‑cases such as {@code null} or empty inputs</li>
 *   <li>exception propagation from {@code getForegroundColorCode}</li>
 * </ul>
 *
 * Because {@code ForegroundCompositeConverterBase} is abstract we create a minimal
 * concrete subclass inside the test file.  The subclass simply returns a
 * configurable colour code so that we can verify the exact output string.
 */
public class ForegroundCompositeConverterBaseTest {

    /**
     * Minimal concrete implementation used only for testing.
     * It returns a colour code supplied at construction time.
     */
    private static class TestForegroundConverter extends ForegroundCompositeConverterBase<String> {
        private final String colourCode;

        TestForegroundConverter(String colourCode) {
            this.colourCode = colourCode;
        }

        @Override
        protected String getForegroundColorCode(String event) {
            // In a real converter the colour might depend on the event.
            // For the tests we just return the pre‑configured code.
            return colourCode;
        }
    }

    /**
     * Helper that builds the expected ANSI‑escaped string.
     */
    private static String expected(String colourCode, String input) {
        // SET_DEFAULT_COLOR = ESC_START + RESET + DEFAULT_FG + ESC_END
        String setDefault = ANSIConstants.ESC_START + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END;
        return ANSIConstants.ESC_START + colourCode + ANSIConstants.ESC_END
                + input + setDefault;
    }

    @Test
    public void testTransformTypicalInput() {
        String colour = "31m"; // red foreground
        String input = "Hello World";
        TestForegroundConverter conv = new TestForegroundConverter(colour);

        String result = conv.transform("anyEvent", input);
        assertEquals(expected(colour, input), result);
    }

    @Test
    public void testTransformEmptyInput() {
        String colour = "32m"; // green foreground
        String input = "";
        TestForegroundConverter conv = new TestForegroundConverter(colour);

        String result = conv.transform("event", input);
        assertEquals(expected(colour, input), result);
    }

    @Test
    public void testTransformNullInput() {
        String colour = "33m"; // yellow foreground
        String input = null;   // StringBuilder will append the literal "null"
        TestForegroundConverter conv = new TestForegroundConverter(colour);

        String result = conv.transform("event", input);
        assertEquals(expected(colour, "null"), result);
    }

    @Test
    public void testTransformNullEvent() {
        // The implementation of getForegroundColorCode does not use the event,
        // therefore null should be accepted.
        String colour = "34m"; // blue foreground
        String input = "msg";
        TestForegroundConverter conv = new TestForegroundConverter(colour);

        String result = conv.transform(null, input);
        assertEquals(expected(colour, input), result);
    }

    @Test
    public void testTransformEmptyColourCode() {
        // Empty colour code – the method still adds the surrounding ESC sequences.
        String colour = "";
        String input = "text";
        TestForegroundConverter conv = new TestForegroundConverter(colour);

        String result = conv.transform("event", input);
        String expected = ANSIConstants.ESC_START + "" + ANSIConstants.ESC_END
                + input
                + ANSIConstants.ESC_START + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END;
        assertEquals(expected, result);
    }

    @Test(expected = IllegalStateException.class)
    public void testTransformExceptionPropagation() {
        // Subclass that deliberately throws an exception from getForegroundColorCode.
        ForegroundCompositeConverterBase<String> conv = new ForegroundCompositeConverterBase<String>() {
            @Override
            protected String getForegroundColorCode(String event) {
                throw new IllegalStateException("forced failure");
            }
        };

        // The exception must bubble up unchanged.
        conv.transform("event", "msg");
    }

    @Test
    public void testTransformLargeInput() {
        String colour = "35m"; // magenta foreground
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('x');
        }
        String largeInput = sb.toString();

        TestForegroundConverter conv = new TestForegroundConverter(colour);
        String result = conv.transform("event", largeInput);
        assertEquals(expected(colour, largeInput), result);
        assertEquals(largeInput.length() + // original payload
                     // ESC_START + colour + ESC_END
                     ANSIConstants.ESC_START.length() + colour.length() + ANSIConstants.ESC_END.length() +
                     // default colour suffix
                     ANSIConstants.ESC_START.length() + ANSIConstants.RESET.length()
                     + ANSIConstants.DEFAULT_FG.length() + ANSIConstants.ESC_END.length(),
                     result.length());
    }
}
