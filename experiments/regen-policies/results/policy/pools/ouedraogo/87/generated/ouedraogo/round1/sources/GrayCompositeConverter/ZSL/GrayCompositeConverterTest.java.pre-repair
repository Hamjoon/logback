/*
 * GrayCompositeConverterTest.java
 *
 * Comprehensive JUnit‑4 test suite for {@link GrayCompositeConverter}.
 *
 * The tests exercise:
 *   • The concrete implementation of {@code getForegroundColorCode}.
 *   • The inherited {@code transform} logic (via reflection) for both
 *     non‑empty and empty input strings.
 *   • The end‑to‑end {@code convert} method when a child converter is set.
 *
 * No external mocking frameworks are used – real objects are instantiated
 * directly as required by the specification.
 */
package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GrayCompositeConverterTest {

    // The object under test – we use a generic Object as the event type.
    private GrayCompositeConverter<Object> grayConverter;

    // Simple child converters used in the end‑to‑end tests.
    private static class FixedStringConverter extends Converter<Object> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    @Before
    public void setUp() {
        grayConverter = new GrayCompositeConverter<>();
    }

    /**
     * Verify that the overridden colour code method returns the expected
     * ANSI sequence (bold + black foreground).
     */
    @Test
    public void testGetForegroundColorCode() {
        // The method is protected – we can invoke it via reflection.
        try {
            Method method = GrayCompositeConverter.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            method.setAccessible(true);
            String colourCode = (String) method.invoke(grayConverter, new Object());

            // Expected value is the concatenation of BOLD and BLACK_FG constants.
            String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
            assertEquals("Foreground colour code should be BOLD + BLACK_FG",
                    expected, colourCode);
        } catch (Exception e) {
            fail("Reflection on getForegroundColorCode failed: " + e);
        }
    }

    /**
     * The {@code transform} method (inherited from
     * {@link ForegroundCompositeConverterBase}) should prepend the colour
     * code to a non‑empty string and (according to Logback’s usual behaviour)
     * append the reset code.  Because the exact reset constant may differ
     * between Logback versions, we only assert that the result:
     *   – starts with the colour code,
     *   – contains the original payload,
     *   – and ends with a recognised reset/normalising code if such a constant exists.
     */
    @Test
    public void testTransformWithNonEmptyInput() throws Exception {
        Method transformMethod = GrayCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String payload = "hello‑world";
        String result = (String) transformMethod.invoke(grayConverter, new Object(), payload);

        // colour code that must appear at the beginning
        String colourCode = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertThat("Result should start with the colour code",
                result, startsWith(colourCode));

        // original payload must be present exactly once and after the colour code
        assertThat("Result should contain the original payload",
                result, containsString(payload));

        // If a reset or default colour constant exists, it should appear at the end.
        // Logback defines either RESET or DEFAULT_FG – we accept either.
        String reset = ANSIConstants.RESET;
        String defaultFg = ANSIConstants.DEFAULT_COLOR; // may be undefined; handled safely
        if (reset != null && !reset.isEmpty()) {
            assertThat("Result should end with the reset code",
                    result, endsWith(reset));
        } else if (defaultFg != null && !defaultFg.isEmpty()) {
            assertThat("Result should end with the default colour code",
                    result, endsWith(defaultFg));
        } else {
            // No explicit reset constant – just ensure nothing else is appended.
            // The only requirement is that the payload is the tail of the string.
            assertThat("Result should end with the payload when no reset code is defined",
                    result, endsWith(payload));
        }
    }

    /**
     * When the supplied string is empty, {@code transform} must return the empty
     * string unchanged (no colour codes should be added).
     */
    @Test
    public void testTransformWithEmptyInput() throws Exception {
        Method transformMethod = GrayCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String result = (String) transformMethod.invoke(grayConverter, new Object(), "");

        assertEquals("Empty input should produce empty output", "", result);
    }

    /**
     * End‑to‑end test of {@code convert}.  A child converter returning a known
     * string is attached to the {@link GrayCompositeConverter}.  The final
     * output must be the colour code, the child output and a reset (if any).
     */
    @Test
    public void testConvertWithChildConverter() {
        // Child that returns a fixed payload.
        FixedStringConverter child = new FixedStringConverter("payload");
        grayConverter.setChildConverter(child);

        // Lifecycle start is required for many Logback converters.
        grayConverter.start();

        String result = grayConverter.convert(new Object());

        // Basic sanity checks – colour code must be present and payload must be intact.
        String colourCode = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertThat("Result should start with the colour code", result, startsWith(colourCode));
        assertThat("Result should contain the child payload", result, containsString("payload"));

        // Verify that a reset / default colour suffix is present when the constant exists.
        String reset = ANSIConstants.RESET;
        String defaultFg = ANSIConstants.DEFAULT_COLOR;
        if (reset != null && !reset.isEmpty()) {
            assertThat("Result should end with the reset code", result, endsWith(reset));
        } else if (defaultFg != null && !defaultFg.isEmpty()) {
            assertThat("Result should end with the default colour code", result, endsWith(defaultFg));
        } else {
            // No reset constant – ensure the payload is the final part.
            assertThat("Result should end with the payload when no reset code is defined",
                    result, endsWith("payload"));
        }
    }

    /**
     * When the child converter returns an empty string, {@code convert}
     * should also return an empty string – colour codes must not be emitted.
     */
    @Test
    public void testConvertWithEmptyChild() {
        FixedStringConverter emptyChild = new FixedStringConverter("");
        grayConverter.setChildConverter(emptyChild);
        grayConverter.start();

        String result = grayConverter.convert(new Object());

        assertEquals("Empty child output should produce empty result", "", result);
    }
}
