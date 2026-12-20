package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class WhiteCompositeConverterTest {

    /**
     * Helper converter that simply returns a constant string.
     */
    private static class ConstantConverter extends Converter<String> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            return value;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(value);
        }
    }

    /**
     * Verify that the overridden {@code getForegroundColorCode} method returns the
     * exact constant defined in {@link ANSIConstants}.
     */
    @Test
    public void getForegroundColorCode_returnsWhiteConstant() {
        WhiteCompositeConverter<String> conv = new WhiteCompositeConverter<>();
        // The test class is in the same package, therefore the protected method is accessible.
        String code = conv.getForegroundColorCode(null);
        assertEquals("Foreground color code must be the WHITE constant",
                ANSIConstants.WHITE_FG, code);
    }

    /**
     * Verify that {@code transform} wraps the supplied text with the correct ANSI
     * escape sequence for white foreground and the reset sequence.
     */
    @Test
    public void transform_wrapsInputWithWhiteAnsiCodes() {
        WhiteCompositeConverter<String> conv = new WhiteCompositeConverter<>();

        String payload = "sample text";
        String result = conv.transform(null, payload);

        // Expected format: <ANSI_START><WHITE_FG>m<payload><ANSI_RESET>
        String expectedPrefix = ANSIConstants.ANSI_START + ANSIConstants.WHITE_FG + "m";
        String expectedSuffix = ANSIConstants.ANSI_RESET;

        assertTrue("Result must start with the white colour ANSI code",
                result.startsWith(expectedPrefix));
        assertTrue("Result must end with the reset ANSI code",
                result.endsWith(expectedSuffix));
        assertTrue("Result must contain the original payload",
                result.contains(payload));
    }

    /**
     * {@code transform} should gracefully handle a {@code null} input string.
     * The contract of the base class is to return {@code null} when the incoming
     * string is {@code null}.
     */
    @Test
    public void transform_withNullInput_returnsNull() {
        WhiteCompositeConverter<String> conv = new WhiteCompositeConverter<>();
        assertNull("Transform of a null input should be null", conv.transform(null, null));
    }

    /**
     * End‑to‑end test of {@code convert}.  We attach a simple child converter
     * that returns a known string and verify that the final output is the
     * child output wrapped in the white ANSI codes.
     */
    @Test
    public void convert_delegatesToChildAndAppliesWhiteColor() {
        WhiteCompositeConverter<String> conv = new WhiteCompositeConverter<>();

        // Child that returns a deterministic payload.
        ConstantConverter child = new ConstantConverter("child-output");
        conv.setChildConverter(child);

        String result = conv.convert("any-event");

        String expectedPrefix = ANSIConstants.ANSI_START + ANSIConstants.WHITE_FG + "m";
        String expectedSuffix = ANSIConstants.ANSI_RESET;
        String expectedInner = "child-output";

        assertNotNull("convert should never return null when a child is present", result);
        assertTrue("Result must start with the white colour ANSI prefix", result.startsWith(expectedPrefix));
        assertTrue("Result must end with the ANSI reset suffix", result.endsWith(expectedSuffix));
        assertTrue("Result must contain the child converter's output", result.contains(expectedInner));
    }

    /**
     * Ensure that when no child converter is set, {@code convert} returns
     * {@code null} (the default behaviour of {@link CompositeConverter}).
     */
    @Test
    public void convert_withoutChild_returnsNull() {
        WhiteCompositeConverter<String> conv = new WhiteCompositeConverter<>();
        assertNull("convert should return null when no child converter is configured",
                conv.convert("event"));
    }
}
