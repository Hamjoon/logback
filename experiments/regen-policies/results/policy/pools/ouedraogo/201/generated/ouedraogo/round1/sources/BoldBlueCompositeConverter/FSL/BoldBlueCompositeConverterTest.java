package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;


import ch.qos.logback.core.pattern.color.BoldBlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import ch.qos.logback.core.pattern.ForegroundCompositeConverterBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link BoldBlueCompositeConverter}.
 *
 * The class under test only overrides {@code getForegroundColorCode},
 * but because it inherits the full conversion chain from
 * {@link ForegroundCompositeConverterBase} we also verify the
 * lifecycle methods provided by {@link ch.qos.logback.core.pattern.DynamicConverter}
 * and the basic type hierarchy.
 */
public class BoldBlueCompositeConverterTest {

    /**
     * Verify that the converter returns the expected ANSI escape sequence
     * (bold + blue foreground).
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldBlue() {
        // Use a concrete type argument – the event itself is not used
        BoldBlueCompositeConverter<String> converter = new BoldBlueCompositeConverter<>();

        // The method does not depend on the event, so we can pass null
        String result = converter.getForegroundColorCode(null);

        // Expected value is the concatenation of the constants defined in ANSIConstants
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertEquals("The ANSI code should be BOLD followed by BLUE foreground", expected, result);
    }

    /**
     * Ensure the concrete class really extends the expected abstract base class.
     */
    @Test
    public void testInheritance() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        assertTrue("BoldBlueCompositeConverter must be a subclass of ForegroundCompositeConverterBase",
                converter instanceof ForegroundCompositeConverterBase);
    }

    /**
     * The {@code start()}, {@code stop()} and {@code isStarted()} methods are
     * inherited from {@link ch.qos.logback.core.pattern.DynamicConverter}
     * (which implements {@link ch.qos.logback.core.spi.LifeCycle}).  The
     * default implementation should correctly toggle the started flag.
     */
    @Test
    public void testLifeCycleMethods() {
        BoldBlueCompositeConverter<Integer> converter = new BoldBlueCompositeConverter<>();

        // Initially the converter must not be started
        assertFalse("Converter should be stopped initially", converter.isStarted());

        // Starting the converter should set the flag to true
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stopping the converter should reset the flag
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    /**
     * When no child converter is attached, invoking {@code convert(...)} must
     * not throw an exception.  The default behaviour of {@link
     * ch.qos.logback.core.pattern.CompositeConverter} is to return {@code null}
     * in that situation.  This test asserts that contract.
     */
    @Test
    public void testConvertWithoutChild_returnsNull() {
        BoldBlueCompositeConverter<String> converter = new BoldBlueCompositeConverter<>();

        // No child converter is set – convert should safely return null
        String output = converter.convert("any event");
        assertNull("convert() should return null when no child converter is configured", output);
    }
}
