package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BoldCyanCompositeConverterTest {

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
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the
     * concatenation of {@link ANSIConstants#BOLD} and {@link ANSIConstants#CYAN_FG}.
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldCyan() throws Exception {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();

        // The method is protected, so we obtain it via reflection.
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);

        String result = (String) m.invoke(converter, (Object) null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG, result);
    }

    /**
     * Verify that {@code convert} wraps the child converter output with the
     * ANSI colour code returned by {@code getForegroundColorCode}.  The exact
     * reset code at the end of the string is implementation‑specific, therefore
     * we only assert the prefix and that the original payload is present.
     */
    @Test
    public void testConvert_wrapsChildOutputWithBoldCyan() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();

        // Set a child that returns a known payload.
        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);

        // The converter must be started before use (Lifecycle contract).
        converter.start();
        assertTrue(converter.isStarted());

        String result = converter.convert("any-event");

        // Expected prefix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertTrue("Result should start with the ANSI bold‑cyan prefix",
                result.startsWith(expectedPrefix));

        // Payload must be present exactly once.
        assertEquals("payload", result.substring(expectedPrefix.length(), result.length()));
    }

    /**
     * Verify that {@code transform} (the method used internally by {@code convert})
     * correctly adds the colour codes around an arbitrary string.
     */
    @Test
    public void testTransform_addsAnsiCodes() throws Exception {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();

        // Obtain the protected transform method via reflection.
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String input = "inner-text";
        String transformed = (String) transformMethod.invoke(converter, (Object) null, input);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertTrue("Transformed string must start with colour prefix", transformed.startsWith(expectedPrefix));
        assertTrue("Transformed string must end with the original payload", transformed.endsWith(input));
    }

    /**
     * Ensure that calling {@code convert} when no child converter is set returns
     * the colour code alone (i.e. the implementation does not throw NPE).
     */
    @Test
    public void testConvert_withoutChild_returnsOnlyColourCode() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();

        // No child converter is set.
        converter.start();
        assertTrue(converter.isStarted());

        String result = converter.convert("event");

        // The result should be exactly the colour code (no additional text).
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG, result);
    }
}
