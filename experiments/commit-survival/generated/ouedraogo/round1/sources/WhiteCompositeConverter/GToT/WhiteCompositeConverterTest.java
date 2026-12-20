package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;

/**
 * Comprehensive JUnit‑4 test suite for {@link WhiteCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functional verification</li>
 *   <li>Edge‑case handling (null arguments, missing child converter)</li>
 *   <li>Interaction with the parent class logic (colour wrapping)</li>
 * </ul>
 *
 * The test class lives in the same package as {@code WhiteCompositeConverter}
 * so that protected members can be accessed directly.
 */
public class WhiteCompositeConverterTest {

    /**
     * Helper {@link Converter} that returns a constant string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String payload;

        FixedStringConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /**
     * 1. Verify that the overridden {@code getForegroundColorCode} method
     *    returns the expected ANSI constant for white foreground.
     */
    @Test
    public void testGetForegroundColorCode_returnsWhiteConstant() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // The method is protected but visible inside the same package.
        String code = converter.getForegroundColorCode(null);
        assertNotNull("ANSI colour code must not be null", code);
        assertEquals("Expected the WHITE foreground constant",
                ANSIConstants.WHITE_FG, code);
    }

    /**
     * 2. Basic functional test of {@code transform}.
     *    The method should wrap the supplied text with the white colour code
     *    and the default reset code (ANSIConstants.DEFAULT_FG).
     */
    @Test
    public void testTransform_wrapsInputWithWhiteCodes() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        String input = "sample text";

        String result = converter.transform(null, input);

        assertNotNull(result);
        // The result must contain the original text.
        assertThat(result, containsString(input));
        // It must start with the white foreground code.
        assertThat(result, startsWith(ANSIConstants.WHITE_FG));
        // It must end with the default colour (reset) code.
        assertThat(result, endsWith(ANSIConstants.DEFAULT_FG));
    }

    /**
     * 3. Edge case – {@code transform} receives a {@code null} input string.
     *    The implementation must not throw a {@link NullPointerException}
     *    and should treat the null as an empty string.
     */
    @Test
    public void testTransform_nullInput_isHandledGracefully() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        String result = converter.transform(null, null);

        assertNotNull("Result must not be null even when input is null", result);
        // Expect only the colour codes with no payload between them.
        String expected = ANSIConstants.WHITE_FG + ANSIConstants.DEFAULT_FG;
        assertEquals("When input is null the payload should be empty", expected, result);
    }

    /**
     * 4. Verify that {@code convert} correctly delegates to the child converter
     *    and then applies the colour wrapping.
     */
    @Test
    public void testConvert_withChildConverter_appliesColourWrapping() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // Child that simply returns a constant string.
        FixedStringConverter child = new FixedStringConverter("child-output");
        converter.setChildConverter(child);

        String result = converter.convert(null);

        assertNotNull(result);
        // Payload should be present.
        assertThat(result, containsString("child-output"));
        // Colour codes must be applied.
        assertThat(result, startsWith(ANSIConstants.WHITE_FG));
        assertThat(result, endsWith(ANSIConstants.DEFAULT_FG));
    }

    /**
     * 5. Edge case – {@code convert} when no child converter is set.
     *    The base implementation should still return a coloured empty string
     *    rather than throwing an exception.
     */
    @Test
    public void testConvert_withoutChildConverter_returnsEmptyColourString() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // Do NOT set a child converter.

        String result = converter.convert(null);

        assertNotNull(result);
        // Expect only the colour codes (no payload).
        String expected = ANSIConstants.WHITE_FG + ANSIConstants.DEFAULT_FG;
        assertEquals("When no child is present the output should be an empty coloured string",
                expected, result);
    }

    /**
     * 6. Verify that the converter respects the {@link LifeCycle} contract:
     *    after {@code start()} the converter reports {@code isStarted()} == true,
     *    and after {@code stop()} it reports false.
     */
    @Test
    public void testLifeCycle_startStopBehaviour() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // Initially not started.
        assertFalse(converter.isStarted());

        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * 7. Ensure that option handling (inherited from {@link DynamicConverter})
     *    does not interfere with colour wrapping. Supplying an empty option list
     *    must leave the behaviour unchanged.
     */
    @Test
    public void testOptionListDoesNotAffectTransform() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        converter.setOptionList(Collections.emptyList());

        String result = converter.transform(null, "opt-test");

        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.WHITE_FG));
        assertThat(result, endsWith(ANSIConstants.DEFAULT_FG));
        assertThat(result, containsString("opt-test"));
    }
}
