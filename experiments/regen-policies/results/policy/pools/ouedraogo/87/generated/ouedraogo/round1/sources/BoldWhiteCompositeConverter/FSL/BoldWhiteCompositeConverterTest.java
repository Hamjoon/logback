package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldWhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldWhiteCompositeConverterTest {

    /**
     * The converter should report a started state after {@code start()} is called
     * and a non‑started state after {@code stop()}.
     */
    @Test
    public void testLifeCycle() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        // initially not started
        assertFalse("Converter should be stopped before start()", converter.isStarted());

        // start and verify
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop and verify
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    /**
     * The protected {@code getForegroundColorCode(..)} method is the only
     * customisation point of {@link BoldWhiteCompositeConverter}.  It must
     * return the ANSI escape sequence for bold white (BOLD + WHITE_FG).
     */
    @Test
    public void testGetForegroundColorCode() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();

        // the method is protected; the test class lives in the same package,
        // therefore it can be accessed directly.
        String code = converter.getForegroundColorCode(null);

        assertEquals("Foreground color code must be BOLD + WHITE_FG",
                ANSIConstants.BOLD + ANSIConstants.WHITE_FG, code);
    }

    /**
     * The {@code transform(..)} implementation inherited from
     * {@link ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase}
     * wraps the supplied text with the colour code returned by
     * {@code getForegroundColorCode(..)} and the reset code defined in
     * {@link ANSIConstants#DEFAULT}.
     *
     * The exact reset suffix is not part of the public contract of this class,
     * therefore the test only asserts that:
     * <ul>
     *   <li>The result starts with the bold‑white prefix.</li>
     *   <li>The original input string appears unchanged inside the result.</li>
     * </ul>
     */
    @Test
    public void testTransformAddsColorPrefix() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        String input = "sample‑message";
        String result = converter.transform(null, input);

        // The result must begin with the bold‑white ANSI prefix.
        assertThat("Result must start with the colour prefix",
                result, startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));

        // The original payload must be present somewhere after the prefix.
        assertThat("Result must contain the original message",
                result, containsString(input));
    }

    /**
     * Verify that {@code transform(..)} behaves sensibly when given an empty
     * string. The colour prefix should still be emitted and the empty payload
     * should not cause a {@code NullPointerException}.
     */
    @Test
    public void testTransformWithEmptyString() {
        BoldWhiteCompositeConverter<Integer> converter = new BoldWhiteCompositeConverter<>();

        String result = converter.transform(123, "");

        assertThat("Even for empty payload the prefix must be present",
                result, startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));

        // No additional characters after the prefix for an empty payload
        // (apart from the optional reset code).  Hence the length must be
        // at most the prefix length plus the length of the reset suffix.
        // We cannot rely on the exact reset suffix, so we just ensure that
        // the result is not shorter than the prefix.
        assertTrue("Result length must be at least the prefix length",
                result.length() >= (ANSIConstants.BOLD + ANSIConstants.WHITE_FG).length());
    }

    /**
     * The {@code transform(..)} method should gracefully handle a {@code null}
     * input string.  According to the contract of the superclass it should
     * return {@code null} rather than throwing an exception.
     */
    @Test
    public void testTransformWithNullInput() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();

        String result = converter.transform(new Object(), null);
        assertNull("Transforming a null payload should return null", result);
    }
}
