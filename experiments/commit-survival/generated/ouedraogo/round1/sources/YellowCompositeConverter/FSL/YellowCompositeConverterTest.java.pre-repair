package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class YellowCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that always returns a constant string.
     */
    private static class ConstantConverter extends Converter<Object> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * Verify that the concrete implementation returns the yellow foreground ANSI code
     * defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCode_returnsYellow() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        // the method is protected, but the test class is in the same package, therefore it is accessible
        String expected = ANSIConstants.YELLOW_FG;
        String actual = converter.getForegroundColorCode(null);
        assertEquals("Foreground color code should be the yellow ANSI constant", expected, actual);
    }

    /**
     * The {@code transform} method should prepend the yellow colour code to the incoming
     * string and leave the original text untouched.  It may also append a reset/default
     * colour code – we only assert the prefix and the presence of the original text.
     */
    @Test
    public void testTransformWrapsMessageWithYellowCode() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        String payload = "sample-message";

        String transformed = converter.transform(null, payload);

        // The transformed string must start with the yellow colour code.
        assertThat("Transformed output should start with the yellow ANSI code",
                transformed, startsWith(ANSIConstants.YELLOW_FG));

        // The original payload must be present somewhere in the result.
        assertThat("Transformed output should contain the original payload",
                transformed, containsString(payload));
    }

    /**
     * When a child converter is attached, {@code convert} must delegate to the child,
     * then apply the colour wrapping.  The final result therefore has the yellow prefix
     * and contains the child’s conversion result.
     */
    @Test
    public void testConvertDelegatesToChildAndWrapsResult() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // Child converter that returns a deterministic string.
        Converter<Object> child = new ConstantConverter("child-output");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // Verify colour prefix.
        assertThat("Result should start with yellow ANSI code", result, startsWith(ANSIConstants.YELLOW_FG));
        // Verify that the child’s output is embedded.
        assertThat("Result should contain the child converter output", result, containsString("child-output"));
    }

    /**
     * Edge‑case: when the child converter returns {@code null}, the {@code transform}
     * method must still apply the colour code to the literal string {@code "null"}.
     * This behaviour mirrors the default implementation of {@link CompositeConverter}
     * which treats a {@code null} child conversion as the string {@code "null"}.
     */
    @Test
    public void testConvertWithNullChildResult() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // Child that deliberately returns null.
        Converter<Object> child = new ConstantConverter(null);
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // The result should still be non‑null and start with the colour code.
        assertNotNull("Result should not be null even when child returns null", result);
        assertThat(result, startsWith(ANSIConstants.YELLOW_FG));
        // The string "null" (the literal representation) should be present.
        assertThat(result, containsString("null"));
    }

    /**
     * Verify that calling {@code convert} without a child converter does not throw
     * an exception and simply returns {@code null}.  This matches the contract of
     * {@link CompositeConverter} where a missing child yields a {@code null} conversion.
     */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        // No child is set.
        String result = converter.convert(new Object());
        assertNull("When no child converter is set, convert should return null", result);
    }
}
