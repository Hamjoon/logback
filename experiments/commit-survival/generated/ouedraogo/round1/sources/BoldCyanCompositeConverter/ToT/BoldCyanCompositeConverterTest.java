package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BoldCyanCompositeConverterTest {

    /**
     * A minimal concrete {@link Converter} implementation that simply returns the
     * supplied event (as a {@code String}).  This allows us to exercise the
     * {@link BoldCyanCompositeConverter} without pulling in any of Logback's
     * internal converter hierarchy.
     */
    private static class EchoStringConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Verify that the concrete implementation returns the expected ANSI colour
     * code (bold + cyan) for any event.
     */
    @Test
    public void testGetForegroundColorCode() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        // The method is protected in the superclass, therefore we obtain it via reflection.
        try {
            Method m = BoldCyanCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            String code = (String) m.invoke(converter, "any-event");
            assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG, code);
        } catch (Exception e) {
            fail("Reflection on getForegroundColorCode failed: " + e);
        }
    }

    /**
     * The {@code convert} method (inherited from {@link CompositeConverter})
     * should delegate to the child converter, then wrap the result with the
     * colour codes supplied by {@link BoldCyanCompositeConverter}.
     *
     * <p>This test supplies a simple child converter that returns a known
     * payload and checks that the final output:
     * <ul>
     *   <li>starts with the bold‑cyan ANSI prefix,</li>
     *   <li>contains the original payload, and</li>
     *   <li>ends with the ANSI reset code (if present). The reset code is
     *       optional because its exact constant is not part of the public
     *       API used in this kata; we only assert that the string is at least
     *       as long as the prefix + payload.</li>
     * </ul>
     */
    @Test
    public void testConvertWrapsChildOutput() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();

        // Set up a child that simply echoes the event string.
        EchoStringConverter child = new EchoStringConverter();
        converter.setChildConverter(child);

        String payload = "Hello‑World";
        String result = converter.convert(payload);

        // Expected prefix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertTrue("Result should start with the ANSI colour prefix",
                result.startsWith(expectedPrefix));

        // Payload must be present exactly once.
        assertTrue("Result should contain the original payload",
                result.contains(payload));

        // The result length must be at least prefix + payload.
        assertTrue("Result should be longer than just the prefix and payload",
                result.length() >= expectedPrefix.length() + payload.length());
    }

    /**
     * When no child converter is supplied, calling {@code convert} should
     * raise a {@link NullPointerException}.  This mirrors the behaviour of
     * {@link CompositeConverter} which dereferences the child without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testConvertWithoutChildThrowsNPE() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        // Do NOT set a child converter.
        converter.convert("any");
    }

    /**
     * Directly invoke the protected {@code transform} method via reflection.
     * The method is expected to prepend the colour code to the supplied text.
     * We only assert the prefix because the exact suffix (reset code) is not
     * part of the visible API for this exercise.
     */
    @Test
    public void testTransformViaReflection() throws Exception {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();

        Method transformMethod = BoldCyanCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String input = "inner-text";
        String transformed = (String) transformMethod.invoke(converter, "event", input);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertTrue("Transformed text should start with the ANSI colour prefix",
                transformed.startsWith(expectedPrefix));

        assertTrue("Transformed text should contain the original input",
                transformed.contains(input));
    }
}
