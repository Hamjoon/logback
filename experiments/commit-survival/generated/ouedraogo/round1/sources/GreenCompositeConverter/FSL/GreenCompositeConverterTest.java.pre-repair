package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GreenCompositeConverterTest {

    /**
     * A minimal {@link Converter} implementation that simply returns the event
     * string it receives. This allows us to exercise the colour‑wrapping logic
     * in {@link GreenCompositeConverter} without involving any of the complex
     * Logback infrastructure.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Verify that {@link GreenCompositeConverter#getForegroundColorCode(Object)}
     * returns the constant defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCodeReturnsGreenConstant() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        // The method is protected in the base class, but we can reach it through
        // the public convert‑pipeline: the colour code must appear at the start
        // of the final string.
        converter.setChildConverter(new EchoConverter());
        String result = converter.convert("any");
        assertThat("Result should start with the green foreground ANSI code",
                result, startsWith(ANSIConstants.GREEN_FG));
    }

    /**
     * The core contract of a colour composite converter is:
     *   result = <GREEN_FG> + childOutput + <RESET>
     * where <RESET> is whatever reset code the base class appends.
     * We assert that the green code is present, the original payload is
     * unchanged, and that the reset code (if any) appears after the payload.
     */
    @Test
    public void testConvertWrapsChildOutputWithGreenAnsiCodes() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // child that returns a known literal
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);

        String payload = "payload‑123";
        String result = converter.convert(payload);

        // The result must contain the payload unchanged
        assertThat(result, containsString(payload));

        // It must start with the green foreground code
        assertThat(result, startsWith(ANSIConstants.GREEN_FG));

        // If the base class defines a reset/clear code we can at least assure
        // that the payload is not the final characters of the result.
        // The reset code is typically the ANSI code for default colour.
        // We check that the string after the payload is not empty.
        int payloadIndex = result.indexOf(payload);
        assertTrue("Payload should be found in the result", payloadIndex >= 0);
        int afterPayload = payloadIndex + payload.length();
        assertTrue("There should be characters after the payload (reset code)",
                afterPayload < result.length());
    }

    /**
     * When the child converter returns an empty string, the colour codes should
     * still be emitted – the payload part is simply empty.
     */
    @Test
    public void testConvertWithEmptyChildOutput() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // child that returns an empty string regardless of input
        Converter<String> emptyChild = new Converter<String>() {
            @Override
            public String convert(String event) {
                return "";
            }
        };
        converter.setChildConverter(emptyChild);

        String result = converter.convert("ignored");
        // Should start with the green code and have at least one more character
        // (the reset code)
        assertThat(result, startsWith(ANSIConstants.GREEN_FG));
        assertTrue("Result should be longer than just the colour start code",
                result.length() > ANSIConstants.GREEN_FG.length());
    }

    /**
     * If no child converter is supplied, the composite converter should return
     * {@code null}. This mirrors the behaviour of {@link CompositeConverter}
     * which delegates to its child and returns {@code null} when the child is
     * absent.
     */
    @Test
    public void testConvertReturnsNullWhenNoChild() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        // deliberately do NOT set a child converter
        assertNull("convert() should return null when child converter is missing",
                converter.convert("any"));
    }

    /**
     * The {@code transform} method (inherited from {@link ForegroundCompositeConverterBase})
     * is protected, but its effect can be observed via {@code convert}. Here we
     * verify that the method does not alter a {@code null} payload – the result
     * should be just the colour code followed by the reset code.
     */
    @Test
    public void testConvertWithNullChildOutput() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // child that returns null
        Converter<String> nullChild = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        converter.setChildConverter(nullChild);

        String result = converter.convert("any");
        // The result should still start with the green code
        assertThat(result, startsWith(ANSIConstants.GREEN_FG));
        // And it should not contain the string "null"
        assertThat(result, not(containsString("null")));
    }
}
