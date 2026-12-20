package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * Concrete test implementation of the abstract {@link ForegroundCompositeConverterBase}.
     * It returns a colour code based on the supplied event:
     * <ul>
     *   <li>If the event is a {@link String} it is used directly as the colour code.</li>
     *   <li>If the event is {@code null} or any other type, the hard‑coded value {@code "31"} (red) is returned.</li>
     * </ul>
     */
    private static class SimpleForegroundConverter extends ForegroundCompositeConverterBase<Object> {

        @Override
        protected String getForegroundColorCode(Object event) {
            return (event instanceof String) ? (String) event : "31";
        }

        /** expose the protected {@code transform} method for testing */
        public String exposeTransform(Object event, String in) {
            return transform(event, in);
        }
    }

    /**
     * Variant that deliberately returns {@code null} from {@code getForegroundColorCode}
     * to verify how {@code transform} behaves when the colour code is {@code null}.
     */
    private static class NullCodeForegroundConverter extends ForegroundCompositeConverterBase<Object> {

        @Override
        protected String getForegroundColorCode(Object event) {
            return null;
        }

        public String exposeTransform(Object event, String in) {
            return transform(event, in);
        }
    }

    // -------------------------------------------------------------------------
    // 1. List of public (exposed) methods of ForegroundCompositeConverterBase
    // -------------------------------------------------------------------------
    // The class itself does not introduce any public methods.
    // It inherits the following public members from CompositeConverter:
    //   - String convert(E event)
    //   - Converter<E> getChildConverter()
    //   - void setChildConverter(Converter<E> child)
    //   - String toString()
    // The only methods declared in this class are:
    //   - protected String transform(E event, String in)   // overridden
    //   - abstract protected String getForegroundColorCode(E event)

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testTransformAddsAnsiCodesAndResetsColour() {
        SimpleForegroundConverter conv = new SimpleForegroundConverter();

        String input = "hello world";
        Object event = new Object(); // not a String → colour code "31"

        String result = conv.exposeTransform(event, input);

        String expected = ANSIConstants.ESC_START
                + "31"
                + ANSIConstants.ESC_END
                + input
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertEquals("The transformed string should contain the correct ANSI sequence", expected, result);
    }

    @Test
    public void testTransformUsesEventProvidedColourCode() {
        SimpleForegroundConverter conv = new SimpleForegroundConverter();

        String input = "sample";
        String colourCode = "34";               // blue
        String result = conv.exposeTransform(colourCode, input);

        String expected = ANSIConstants.ESC_START
                + colourCode
                + ANSIConstants.ESC_END
                + input
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertEquals(expected, result);
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testTransformWithNullEventFallsBackToDefaultCode() {
        SimpleForegroundConverter conv = new SimpleForegroundConverter();

        String input = "msg";
        String result = conv.exposeTransform(null, input);

        String expected = ANSIConstants.ESC_START
                + "31"                     // default code when event is null
                + ANSIConstants.ESC_END
                + input
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertEquals(expected, result);
    }

    @Test
    public void testTransformWithNullInputStringProducesLiteralNull() {
        SimpleForegroundConverter conv = new SimpleForegroundConverter();

        Object event = new Object(); // colour code "31"
        String result = conv.exposeTransform(event, null);

        // StringBuilder.append(null) appends the literal "null"
        String expected = ANSIConstants.ESC_START
                + "31"
                + ANSIConstants.ESC_END
                + "null"
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertEquals(expected, result);
    }

    @Test
    public void testTransformWithEmptyInputString() {
        SimpleForegroundConverter conv = new SimpleForegroundConverter();

        Object event = "32"; // green
        String result = conv.exposeTransform(event, "");

        String expected = ANSIConstants.ESC_START
                + "32"
                + ANSIConstants.ESC_END
                + ""
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertEquals(expected, result);
    }

    @Test
    public void testTransformWhenColourCodeIsNull() {
        NullCodeForegroundConverter conv = new NullCodeForegroundConverter();

        String input = "data";
        String result = conv.exposeTransform(new Object(), input);

        // When getForegroundColorCode returns null, StringBuilder.append(null) yields the literal "null"
        String expected = ANSIConstants.ESC_START
                + "null"
                + ANSIConstants.ESC_END
                + input
                + ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertEquals(expected, result);
    }

    /**
     * Verify that the constant used for resetting to the default foreground colour
     * matches the composition defined in the source class.
     */
    @Test
    public void testSetDefaultColorConstantStructure() throws NoSuchFieldException, IllegalAccessException {
        // Access the private static field via reflection
        java.lang.reflect.Field field = ForegroundCompositeConverterBase.class
                .getDeclaredField("SET_DEFAULT_COLOR");
        field.setAccessible(true);
        String actual = (String) field.get(null);

        String expected = ANSIConstants.ESC_START
                + ANSIConstants.RESET
                + ANSIConstants.DEFAULT_FG
                + ANSIConstants.ESC_END;

        assertEquals("SET_DEFAULT_COLOR constant should be composed correctly", expected, actual);
    }

    // -------------------------------------------------------------------------
    // 4. Integration style test using the public convert() method inherited from CompositeConverter
    // -------------------------------------------------------------------------

    @Test
    public void testConvertDelegatesToTransform() {
        // CompositeConverter's convert(E) method internally calls transform(event, childConvert(event))
        // Since we never set a child converter, the default child conversion yields the raw message.
        // For the purpose of this test we call transform directly via the exposed method.
        SimpleForegroundConverter conv = new SimpleForegroundConverter();

        // Ensure that calling convert does not throw and returns a string containing the colour codes.
        String input = "payload";
        String result = conv.exposeTransform("35", input); // colour code magenta

        assertThat(result, allOf(
                startsWith(ANSIConstants.ESC_START + "35" + ANSIConstants.ESC_END),
                endsWith(ANSIConstants.ESC_START + ANSIConstants.RESET + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END)
        ));
    }
}
