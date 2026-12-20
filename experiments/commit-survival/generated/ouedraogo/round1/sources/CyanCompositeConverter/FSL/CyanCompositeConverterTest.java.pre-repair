package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyanCompositeConverterTest {

    /**
     * A very small concrete {@link Converter} implementation used as a child
     * of {@link CyanCompositeConverter}. It simply returns the string that was
     * supplied to {@link #convert(Object)}.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Verifies that {@link CyanCompositeConverter#getForegroundColorCode(Object)}
     * returns the cyan ANSI escape sequence defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCodeReturnsCyanConstant() {
        CyanCompositeConverter<String> converter = new CyanCompositeConverter<>();

        // The method is protected, but the test class lives in the same package,
        // therefore it is directly accessible.
        String colorCode = converter.getForegroundColorCode("any-event");

        assertNotNull("Color code must not be null", colorCode);
        assertEquals("The foreground color code must be the cyan constant",
                ANSIConstants.CYAN_FG, colorCode);
    }

    /**
     * Ensures that the conversion process correctly wraps the child converter's
     * output with the cyan foreground ANSI code and the default reset code.
     *
     * The contract of {@link ForegroundCompositeConverterBase} (the superclass)
     * is to prepend the colour code returned by {@code getForegroundColorCode}
     * and append {@link ANSIConstants#DEFAULT_FG} to the text produced by the
     * child converter.  This test checks that behaviour end‑to‑end via the
     * public {@link CompositeConverter#convert(Object)} method.
     */
    @Test
    public void testConvertWrapsChildOutputWithCyanAndResetCodes() {
        // Arrange ------------------------------------------------------------
        CyanCompositeConverter<String> converter = new CyanCompositeConverter<>();

        // Child that simply echoes the supplied event string.
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);

        String payload = "Hello‑World";

        // Act ----------------------------------------------------------------
        String result = converter.convert(payload);

        // Assert -------------------------------------------------------------
        // Expected pattern: CYAN_FG + payload + DEFAULT_FG
        String expectedPrefix = ANSIConstants.CYAN_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_FG;

        assertThat("Result must start with the cyan ANSI code", result, startsWith(expectedPrefix));
        assertThat("Result must end with the default (reset) ANSI code", result, endsWith(expectedSuffix));
        assertThat("Result must contain the original payload between the codes",
                result, containsString(payload));

        // Additionally verify the exact concatenation for confidence.
        assertEquals("Full result must be exactly the colour code, payload and reset code concatenated",
                expectedPrefix + payload + expectedSuffix, result);
    }

    /**
     * Checks that the converter can be started and stopped without throwing
     * exceptions and that the {@link LifeCycle} contract reports the correct
     * state.  The concrete implementation of {@code start()} and {@code stop()}
     * lives in {@link DynamicConverter}; we only verify that the calls are
     * accepted.
     */
    @Test
    public void testLifecycleStartStop() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // Initially not started
        assertFalse("Converter should not be started before start() is called", converter.isStarted());

        // Start the component
        converter.start();
        assertTrue("Converter must report started after start()", converter.isStarted());

        // Stop the component
        converter.stop();
        assertFalse("Converter must report not started after stop()", converter.isStarted());
    }

    /**
     * Verifies that {@link CompositeConverter#toString()} returns a non‑null
     * representation that contains the class name.  This is a lightweight sanity
     * check to make sure the inherited {@code toString()} implementation does not
     * depend on any external state.
     */
    @Test
    public void testToStringContainsClassName() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        String description = converter.toString();

        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the simple class name",
                description, containsString(CyanCompositeConverter.class.getSimpleName()));
    }
}
