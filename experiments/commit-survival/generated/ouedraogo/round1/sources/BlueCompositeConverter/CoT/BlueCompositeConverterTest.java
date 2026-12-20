package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link BlueCompositeConverter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public API – the {@code convert} method inherited from {@link CompositeConverter}.</li>
 *   <li>Protected behaviour – {@code getForegroundColorCode} and {@code transform}.</li>
 *   <li>Edge‑cases such as {@code null} events, {@code null} child converters and empty child output.</li>
 * </ul>
 *
 * <p>Because {@code BlueCompositeConverter} does not declare any public methods of its own,
 * the only public entry point we can exercise directly is {@code convert(E)} which is
 * defined in the superclass hierarchy.</p>
 */
public class BlueCompositeConverterTest {

    /**
     * A tiny concrete {@link Converter} implementation that simply returns a
     * predefined string.  It allows us to verify that the composite correctly
     * delegates to its child and wraps the result with the ANSI colour code.
     */
    private static class EchoConverter extends Converter<Object> {
        private final String payload;

        EchoConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /**
     * Subclass that exposes the protected {@code transform} method for direct testing.
     */
    private static class TestableBlueCompositeConverter extends BlueCompositeConverter<Object> {
        @Override
        public String transform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    /**
     * Verify that {@code getForegroundColorCode} returns the constant defined
     * in {@link ANSIConstants#BLUE_FG} irrespective of the supplied event
     * (including {@code null}).
     */
    @Test
    public void getForegroundColorCode_returnsBlueConstant() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        // Normal (non‑null) event
        assertEquals(ANSIConstants.BLUE_FG, converter.getForegroundColorCode(new Object()));
        // Null event – method should still return the constant and not throw NPE
        assertEquals(ANSIConstants.BLUE_FG, converter.getForegroundColorCode(null));
    }

    /**
     * The {@code convert} method should delegate to the child converter,
     * then prepend the blue colour code and append the reset code (if any).
     * The exact reset suffix is implementation‑specific, therefore we only
     * assert that the result contains the expected colour code and the original
     * child output.
     */
    @Test
    public void convert_wrapsChildOutputWithBlueCode() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        EchoConverter child = new EchoConverter("hello");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // The result must contain the blue colour code at the beginning
        assertTrue("Result should start with blue colour code",
                result.startsWith(ANSIConstants.BLUE_FG));

        // The payload from the child must be present
        assertTrue("Result should contain the child payload",
                result.contains("hello"));
    }

    /**
     * When the child converter returns an empty string, the composite should
     * still produce a string that contains the colour code (i.e. it does not
     * collapse to {@code null} or throw an exception).
     */
    @Test
    public void convert_withEmptyChildOutput_stillContainsColourCode() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        EchoConverter child = new EchoConverter("");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null", result);
        assertTrue("Result should start with blue colour code", result.startsWith(ANSIConstants.BLUE_FG));
    }

    /**
     * If no child converter is set, the implementation should gracefully handle
     * the situation (the base class typically treats a missing child as an empty
     * string).  The test asserts that no exception is thrown and that the colour
     * code is still present.
     */
    @Test
    public void convert_withoutChildConverter_handlesGracefully() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        // Do NOT set a child converter

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null even when child is missing", result);
        assertTrue("Result should still start with blue colour code", result.startsWith(ANSIConstants.BLUE_FG));
    }

    /**
     * Directly test the protected {@code transform} method using the
     * {@link TestableBlueCompositeConverter} subclass.  The method should prepend
     * the blue colour code to the supplied input string.
     */
    @Test
    public void transform_prependBlueCode() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();

        String input = "payload";
        String transformed = converter.transform(new Object(), input);

        assertTrue("Transformed string must start with blue colour code",
                transformed.startsWith(ANSIConstants.BLUE_FG));
        assertTrue("Transformed string must contain original payload",
                transformed.contains(input));
    }

    /**
     * Edge case: {@code transform} receives a {@code null} input string.
     * The expected behaviour (as per the typical implementation of the
     * ForegroundCompositeConverterBase) is to treat {@code null} as an empty
     * string – the method must not throw a {@link NullPointerException}.
     */
    @Test
    public void transform_withNullInput_returnsOnlyColourCode() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();

        String transformed = converter.transform(new Object(), null);

        assertNotNull("Transformed result must not be null", transformed);
        // At minimum the colour code must be present; the rest may be empty.
        assertTrue("Result should start with blue colour code", transformed.startsWith(ANSIConstants.BLUE_FG));
    }
}
