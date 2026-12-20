package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link BoldRedCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functionality of the converter (wrapping child output with ANSI codes)</li>
 *   <li>Edge‑case handling such as null events, null child converters and null/empty child output.</li>
 * </ul>
 *
 * The test class is written for JUnit 4.
 */
public class BoldRedCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a predefined string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String toReturn;

        FixedStringConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(String event) {
            return toReturn;
        }
    }

    /**
     * Helper method to invoke the protected {@code getForegroundColorCode}
     * via reflection.
     */
    private String invokeGetForegroundColorCode(BoldRedCompositeConverter<String> converter,
                                                String event) throws Exception {
        Method m = BoldRedCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    // -------------------------------------------------------------------------
    // 1. Basic behaviour tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCodeReturnsBoldRed() throws Exception {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, "anyEvent");
        assertEquals("The foreground color code must be BOLD + RED_FG",
                ANSIConstants.BOLD + ANSIConstants.RED_FG, code);
    }

    @Test
    public void testConvertWrapsChildOutputWithBoldRedAndReset() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();

        // Child that simply returns "payload"
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert("event");

        // Expected format: BOLD + RED_FG + childOutput + DEFAULT_COLOR (reset)
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_COLOR; // Logback uses DEFAULT_COLOR as the reset code

        assertTrue("Result should start with the bold‑red ANSI prefix",
                result.startsWith(expectedPrefix));
        assertTrue("Result should end with the default (reset) ANSI suffix",
                result.endsWith(expectedSuffix));
        assertTrue("Result should contain the child output between the codes",
                result.contains("payload"));
        assertEquals("Full result should be exactly prefix + payload + suffix",
                expectedPrefix + "payload" + expectedSuffix, result);
    }

    // -------------------------------------------------------------------------
    // 2. Edge‑case tests
    // -------------------------------------------------------------------------

    @Test
    public void testConvertWithNullChildConverterReturnsNull() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        // Do NOT set a child converter → child is null
        String result = converter.convert("event");
        assertNull("When no child converter is set, convert() should return null", result);
    }

    @Test
    public void testConvertWhenChildReturnsNull() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();

        // Child that returns null
        FixedStringConverter child = new FixedStringConverter(null);
        converter.setChildConverter(child);

        String result = converter.convert("event");

        // According to the base implementation, a null child output is treated as an empty string.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_COLOR;

        assertEquals("When child returns null, the converter should wrap an empty string",
                expectedPrefix + "" + expectedSuffix, result);
    }

    @Test
    public void testConvertWhenChildReturnsEmptyString() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();

        // Child that returns an empty string
        FixedStringConverter child = new FixedStringConverter("");
        converter.setChildConverter(child);

        String result = converter.convert("event");

        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + "" + ANSIConstants.DEFAULT_COLOR;
        assertEquals("Empty child output must still be wrapped by the ANSI codes", expected, result);
    }

    @Test
    public void testConvertWithNullEventDoesNotThrow() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();

        // Child that ignores the event and returns a constant string
        FixedStringConverter child = new FixedStringConverter("constant");
        converter.setChildConverter(child);

        // Passing null as the event should be safe – the converter should still apply the colour codes.
        String result = converter.convert(null);

        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + "constant" + ANSIConstants.DEFAULT_COLOR;
        assertEquals("Null event should be handled gracefully", expected, result);
    }

    // -------------------------------------------------------------------------
    // 3. Additional sanity checks (public API exposure)
    // -------------------------------------------------------------------------

    @Test
    public void testPublicMethodsExistence() throws NoSuchMethodException {
        // Verify that the public API declared in the specification is present.
        // The class itself only declares the overridden protected method, but the
        // public API is inherited from CompositeConverter/DynamicConverter.
        // We check that the inherited public method `convert` is available.
        BoldRedCompositeConverter.class.getMethod("convert", Object.class);
    }

    @Test
    public void testLifecycleMethodsAreInheritedAndFunctional() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();

        // The converter implements LifeCycle via its super‑classes.
        assertFalse("Initially the converter should not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }
}
