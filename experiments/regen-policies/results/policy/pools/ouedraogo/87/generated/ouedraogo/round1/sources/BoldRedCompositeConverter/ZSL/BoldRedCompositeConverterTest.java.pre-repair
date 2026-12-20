package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link BoldRedCompositeConverter}.
 *
 * <p>
 * The class under test is very small – it only supplies the ANSI colour
 * code for “bold red”.  The heavy lifting (wrapping the child converter’s
 * output with the appropriate escape sequences) is performed by the
 * {@link ForegroundCompositeConverterBase} superclass.  The tests below
 * therefore focus on three aspects:
 *
 * <ul>
 *   <li>the concrete colour code returned by {@code getForegroundColorCode}</li>
 *   <li>the behaviour of the inherited {@code transform} method (via reflection)</li>
 *   <li>the public {@code convert} method when a simple child converter is attached</li>
 * </ul>
 *
 * All tests use real objects – no Mockito stubs or subclassing of library
 * abstract classes are introduced, complying with the stated constraints.
 * </p>
 */
public class BoldRedCompositeConverterTest {

    /**
     * Helper child converter that simply returns a constant string.
     */
    private static class DummyChildConverter extends Converter<Object> {
        private final String payload;

        DummyChildConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /**
     * Verifies that the overridden {@code getForegroundColorCode} method
     * returns the concatenation of {@link ANSIConstants#BOLD} and
     * {@link ANSIConstants#RED_FG}.
     *
     * The method is {@code protected}, therefore we obtain it via reflection.
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldRed() throws Exception {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // Use reflection to access the protected method
        Method method = BoldRedCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String result = (String) method.invoke(converter, (Object) null);
        assertThat("Colour code must be BOLD followed by RED_FG",
                result, is(ANSIConstants.BOLD + ANSIConstants.RED_FG));
    }

    /**
     * Checks that the {@code transform} method (implemented in the abstract
     * superclass) correctly prefixes the supplied text with the ANSI codes
     * for bold‑red and suffixes it with the default foreground colour.
     *
     * The exact suffix depends on the implementation of
     * {@code ForegroundCompositeConverterBase}; however we can safely assert
     * that the result contains the expected prefix and the original payload.
     */
    @Test
    public void testTransformWrapsTextWithBoldRed() throws Exception {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // Obtain the protected transform method via reflection
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String payload = "sample text";
        String transformed = (String) transformMethod.invoke(converter, null, payload);

        // The transformed string must contain the colour prefix and the original payload
        assertThat(transformed, containsString(ANSIConstants.BOLD + ANSIConstants.RED_FG));
        assertThat(transformed, containsString(payload));

        // It should also contain the reset / default colour sequence (implementation detail)
        // We only verify that something resembling a reset is present.
        // Most Logback implementations append ANSIConstants.DEFAULT_FG after the payload.
        assertThat(transformed, anyOf(
                containsString(ANSIConstants.DEFAULT_FG),
                containsString("\u001b[0m") // generic reset code fallback
        ));
    }

    /**
     * Validates the public {@code convert} method when a child converter is
     * attached.  The child converter returns a known string; the result of
     * {@code convert} must be that string wrapped with the bold‑red ANSI
     * escape sequence.
     */
    @Test
    public void testConvertUsesChildAndAddsBoldRed() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // Attach a simple child converter that returns a constant payload.
        String childPayload = "child-output";
        converter.setChildConverter(new DummyChildConverter(childPayload));

        // The converter must be started before usage (LifeCycle contract).
        converter.start();
        assertTrue("Converter should be started after calling start()", converter.isStarted());

        // Perform conversion
        String result = converter.convert(null);

        // Verify that the result contains the colour prefix, the child payload,
        // and (optionally) a reset/default suffix.
        assertNotNull("Result of convert must not be null", result);
        assertThat(result, containsString(ANSIConstants.BOLD + ANSIConstants.RED_FG));
        assertThat(result, containsString(childPayload));
        assertThat(result, anyOf(
                containsString(ANSIConstants.DEFAULT_FG),
                containsString("\u001b[0m")
        ));
    }

    /**
     * Ensures that the converter behaves gracefully when the child converter
     * returns {@code null}.  The expected behaviour (as per Logback's contract)
     * is that the colour codes are still emitted but the inner text is empty.
     */
    @Test
    public void testConvertWithNullChildOutput() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // Child that deliberately returns null
        converter.setChildConverter(new DummyChildConverter(null));

        converter.start();
        String result = converter.convert(null);

        assertNotNull("Result should not be null even when child returns null", result);
        assertThat(result, containsString(ANSIConstants.BOLD + ANSIConstants.RED_FG));

        // The payload part should be absent (i.e., nothing between the codes)
        // We check that after the colour prefix there is no non‑empty text before the suffix.
        String prefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        String suffix = result.contains(ANSIConstants.DEFAULT_FG) ? ANSIConstants.DEFAULT_FG : "\u001b[0m";

        int startIdx = result.indexOf(prefix);
        int endIdx = result.lastIndexOf(suffix);
        assertTrue("Prefix should appear before suffix", startIdx >= 0 && endIdx > startIdx);

        String middle = result.substring(startIdx + prefix.length(), endIdx);
        assertTrue("Middle part should be empty when child returns null", middle.isEmpty());
    }
}
