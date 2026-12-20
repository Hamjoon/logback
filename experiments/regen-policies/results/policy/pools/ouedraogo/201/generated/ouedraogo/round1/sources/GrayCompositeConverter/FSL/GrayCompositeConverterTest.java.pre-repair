package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.GrayCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link GrayCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>that the foreground colour code returned by {@code getForegroundColorCode}
 *       matches the expected ANSI constants (BOLD + BLACK_FG);</li>
 *   <li>that the {@code convert} method correctly wraps the child converter's
 *       output with the colour code and the reset code;</li>
 *   <li>that the lifecycle methods inherited from {@link ch.qos.logback.core.spi.LifeCycle}
 *       work as specified.</li>
 * </ul>
 *
 * No external mocking frameworks are used; a minimal concrete {@link Converter}
 * implementation is supplied as the child converter.
 */
public class GrayCompositeConverterTest {

    /**
     * Simple {@link Converter} that returns a constant string.
     */
    private static class DummyChildConverter extends Converter<Object> {
        private final String payload;

        DummyChildConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            // The event is ignored – the purpose of this converter is only to
            // provide a deterministic output for the tests.
            return payload;
        }
    }

    /**
     * Helper that creates a {@link GrayCompositeConverter} with the supplied
     * child converter attached.
     *
     * @param child the child converter that will produce the inner text
     * @return a fully configured {@link GrayCompositeConverter}
     */
    private GrayCompositeConverter<Object> createGrayConverter(Converter<Object> child) {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        // The CompositeConverter API expects a child converter to be set via
        // the public setter.
        gray.setChildConverter(child);
        // Start the converter to satisfy the LifeCycle contract.
        gray.start();
        return gray;
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns
     * the exact combination of {@link ANSIConstants#BOLD} and
     * {@link ANSIConstants#BLACK_FG}.
     *
     * Because the method is protected we invoke it via reflection.
     */
    @Test
    public void testGetForegroundColorCodeMatchesConstants() throws Exception {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();

        // Use reflection to make the protected method accessible.
        Method method = GrayCompositeConverter.class.getDeclaredMethod(
                "getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Pass a dummy event (null is acceptable for this implementation).
        String result = (String) method.invoke(gray, (Object) null);

        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertEquals("Foreground colour code should be BOLD + BLACK_FG",
                expected, result);
    }

    /**
     * The core behaviour of {@link GrayCompositeConverter} is to wrap the
     * output of its child converter with the colour start sequence and a
     * reset sequence (ANSIConstants.DEFAULT). This test checks that contract.
     */
    @Test
    public void testConvertWrapsChildOutputWithAnsiCodes() {
        final String childText = "payload";
        Converter<Object> child = new DummyChildConverter(childText);

        GrayCompositeConverter<Object> gray = createGrayConverter(child);

        // The event argument is irrelevant for the dummy child.
        String result = gray.convert(new Object());

        // Expected prefix and suffix based on the implementation in
        // ForegroundCompositeConverterBase (which adds the reset code after
        // the child output).
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.DEFAULT; // reset to default colour

        assertNotNull("Result must not be null", result);
        assertTrue("Result must start with the colour start sequence",
                result.startsWith(expectedPrefix));
        assertTrue("Result must end with the reset sequence",
                result.endsWith(expectedSuffix));
        assertTrue("Result must contain the child text in the middle",
                result.contains(childText));

        // For completeness, verify the exact concatenation.
        String expected = expectedPrefix + childText + expectedSuffix;
        assertEquals("Full coloured output does not match expected format",
                expected, result);
    }

    /**
     * Ensure that the converter correctly handles a {@code null} event.
     * The child converter we use safely ignores the event, so the behaviour
     * should be identical to the non‑null case.
     */
    @Test
    public void testConvertWithNullEvent() {
        Converter<Object> child = new DummyChildConverter("nullEvent");
        GrayCompositeConverter<Object> gray = createGrayConverter(child);

        String result = gray.convert(null); // passing null as the event

        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG
                + "nullEvent"
                + ANSIConstants.DEFAULT;

        assertEquals("Conversion with a null event should still wrap the child output",
                expected, result);
    }

    /**
     * Verify the LifeCycle contract: {@code start()} must set the
     * {@code started} flag, and {@code stop()} must clear it.
     */
    @Test
    public void testLifeCycleStartStop() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();

        // Initially the converter is not started.
        assertFalse("Converter should not be started before start()", gray.isStarted());

        gray.start();
        assertTrue("Converter should be started after start()", gray.isStarted());

        gray.stop();
        assertFalse("Converter should not be started after stop()", gray.isStarted());
    }

    /**
     * A sanity check that, when no child converter is set, {@code convert}
     * returns {@code null}. This mirrors the behaviour of {@link CompositeConverter}
     * which returns {@code null} if {@code getChildConverter()} is {@code null}.
     */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        gray.start(); // start the converter but do *not* set a child

        String result = gray.convert(new Object());
        assertNull("When no child converter is configured, convert() should return null", result);
    }
}
