package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Simple concrete implementation of {@link ForegroundCompositeConverterBase}
     * that allows us to inject the foreground colour code that should be used
     * for the test cases.
     */
    private static class TestForegroundConverter extends ForegroundCompositeConverterBase<Object> {

        /** colour code that will be returned by {@link #getForegroundColorCode(Object)} */
        private final String colourCode;

        TestForegroundConverter(String colourCode) {
            this.colourCode = colourCode;
        }

        @Override
        protected String getForegroundColorCode(Object event) {
            // ignore the event – just return the configured colour code
            return colourCode;
        }

        /** expose the protected {@code transform} method for direct testing */
        String transformPublic(Object event, String in) {
            return super.transform(event, in);
        }
    }

    /**
     * Minimal {@link Converter} implementation used as a child converter for
     * {@link CompositeConverter}. It simply returns a string that contains the
     * supplied event.
     */
    private static class SimpleChildConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return "child:" + String.valueOf(event);
        }

        @Override
        public void write(StringBuilder buf, Object event) {
            buf.append(convert(event));
        }
    }

    // -----------------------------------------------------------------------
    // Helper to build the expected ANSI wrapped string
    // -----------------------------------------------------------------------
    private static String expectedWrapped(String colourCode, String message) {
        // constants from ANSIConstants
        String escStart = ANSIConstants.ESC_START;
        String escEnd   = ANSIConstants.ESC_END;
        String reset    = ANSIConstants.RESET;
        String defaultFg = ANSIConstants.DEFAULT_FG;

        StringBuilder sb = new StringBuilder();
        sb.append(escStart);
        sb.append(colourCode);
        sb.append(escEnd);
        sb.append(message);
        sb.append(escStart).append(reset).append(defaultFg).append(escEnd);
        return sb.toString();
    }

    // -----------------------------------------------------------------------
    // Basic functionality tests for the protected transform method
    // -----------------------------------------------------------------------
    @Test
    public void testTransformBasic() {
        TestForegroundConverter conv = new TestForegroundConverter("31"); // red
        String result = conv.transformPublic(new Object(), "hello");
        assertEquals(expectedWrapped("31", "hello"), result);
    }

    @Test
    public void testTransformEmptyInput() {
        TestForegroundConverter conv = new TestForegroundConverter("32"); // green
        String result = conv.transformPublic(new Object(), "");
        assertEquals(expectedWrapped("32", ""), result);
    }

    @Test
    public void testTransformNullInput() {
        TestForegroundConverter conv = new TestForegroundConverter("33"); // yellow
        String result = conv.transformPublic(new Object(), null);
        // StringBuilder appends the literal "null" when the argument is null
        assertEquals(expectedWrapped("33", "null"), result);
    }

    @Test
    public void testTransformNullEvent() {
        TestForegroundConverter conv = new TestForegroundConverter("34"); // blue
        // event is null – the colour code does not depend on the event
        String result = conv.transformPublic(null, "msg");
        assertEquals(expectedWrapped("34", "msg"), result);
    }

    @Test
    public void testTransformNullColourCode() {
        TestForegroundConverter conv = new TestForegroundConverter(null);
        String result = conv.transformPublic(new Object(), "data");
        // When colourCode is null, StringBuilder appends the literal "null"
        assertEquals(expectedWrapped("null", "data"), result);
    }

    // -----------------------------------------------------------------------
    // Tests for the public convert(E) method inherited from CompositeConverter
    // -----------------------------------------------------------------------
    @Test
    public void testConvertWithChildConverter() {
        TestForegroundConverter conv = new TestForegroundConverter("35"); // magenta
        SimpleChildConverter child = new SimpleChildConverter();
        conv.setChildConverter(child);

        // Expected: colour code + child output + reset/default
        String expected = expectedWrapped("35", child.convert("event"));
        String actual   = conv.convert("event");
        assertEquals(expected, actual);
    }

    @Test
    public void testConvertWithoutChildConverter() {
        TestForegroundConverter conv = new TestForegroundConverter("36"); // cyan
        // No child converter is set – CompositeConverter should treat the
        // input as an empty string (the actual implementation of CompositeConverter
        // does exactly that).
        String expected = expectedWrapped("36", "");
        String actual   = conv.convert("anyEvent");
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------------
    // Edge‑case validation for convert when child returns null
    // -----------------------------------------------------------------------
    @Test
    public void testConvertChildReturnsNull() {
        TestForegroundConverter conv = new TestForegroundConverter("37"); // white
        Converter<Object> nullReturningChild = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };
        conv.setChildConverter(nullReturningChild);

        // The parent will receive a null string; StringBuilder will turn it into
        // the literal "null".
        String expected = expectedWrapped("37", "null");
        String actual   = conv.convert("evt");
        assertEquals(expected, actual);
    }
}
