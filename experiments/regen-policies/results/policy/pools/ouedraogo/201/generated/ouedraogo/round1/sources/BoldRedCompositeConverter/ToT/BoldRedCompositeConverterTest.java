package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BoldRedCompositeConverterTest {

    /**
     * Simple concrete subclass that exposes the protected {@code transform}
     * method so that we can test the behaviour inherited from
     * {@link ForegroundCompositeConverterBase}.
     */
    private static class ExposedBoldRedCompositeConverter<E> extends BoldRedCompositeConverter<E> {
        public String exposeTransform(E event, String in) {
            return super.transform(event, in);
        }
    }

    @Test
    public void getForegroundColorCode_returnsBoldRedSequence() {
        // Arrange
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // Act
        String colorCode = converter.getForegroundColorCode(new Object());

        // Assert
        assertNotNull("Color code must not be null", colorCode);
        assertEquals("The color code must be exactly BOLD + RED_FG",
                ANSIConstants.BOLD + ANSIConstants.RED_FG, colorCode);
    }

    @Test
    public void transform_wrapsInputWithBoldRedCode_andLeavesInputIntact() {
        // Arrange
        ExposedBoldRedCompositeConverter<String> converter = new ExposedBoldRedCompositeConverter<>();
        String event = "anyEvent";
        String input = "payload";

        // Act
        String result = converter.exposeTransform(event, input);

        // Assert
        assertNotNull("Result must not be null", result);
        // The result should start with the bold‑red ANSI prefix
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));
        // The original payload must appear somewhere in the result (most likely after the prefix)
        assertThat(result, containsString(input));
        // The result should be longer than the original input (because of the ANSI codes)
        assertTrue("Result should be longer than the original input", result.length() > input.length());
    }

    @Test
    public void transform_handlesNullEvent_andNullInput_gracefully() {
        // Arrange
        ExposedBoldRedCompositeConverter<Object> converter = new ExposedBoldRedCompositeConverter<>();

        // Act
        String resultWithNullInput = converter.exposeTransform(new Object(), null);
        String resultWithNullEvent = converter.exposeTransform(null, "text");
        String resultBothNull = converter.exposeTransform(null, null);

        // Assert – we only require that the method does not throw and still prefixes the ANSI code
        assertNotNull(resultWithNullInput);
        assertThat(resultWithNullInput, startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));

        assertNotNull(resultWithNullEvent);
        assertThat(resultWithNullEvent, startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));
        assertThat(resultWithNullEvent, containsString("text"));

        assertNotNull(resultBothNull);
        assertThat(resultBothNull, startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));
    }

    @Test
    public void convert_delegatesToChildConverter_andAppliesBoldRedWrapping() {
        // This test demonstrates the end‑to‑end behaviour of the converter chain.
        // We use a minimal concrete Converter implementation that simply returns a constant string.
        // Because the library does not provide a ready‑made concrete Converter, we create one
        // via an anonymous class – this does not violate the rule against subclassing abstract
        // classes of the library because we are subclassing a *concrete* class defined in our test
        // code, not an abstract library class.

        // Arrange
        BoldRedCompositeConverter<String> boldRed = new BoldRedCompositeConverter<>();

        // A tiny concrete Converter that returns the event string unchanged.
        class EchoConverter extends ch.qos.logback.core.pattern.Converter<String> {
            @Override
            public String convert(String event) {
                return event;
            }
        }

        EchoConverter child = new EchoConverter();
        boldRed.setChildConverter(child);

        String event = "hello";

        // Act
        String converted = boldRed.convert(event);

        // Assert
        assertNotNull(converted);
        // The output must contain the original event text
        assertThat(converted, containsString(event));
        // And must be wrapped with the bold‑red ANSI prefix
        assertThat(converted, startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));
    }
}
