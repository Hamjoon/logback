package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.pattern.color.MagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import org.junit.Before;
import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.*;

public class MagentaCompositeConverterTest {

    private MagentaCompositeConverter<Object> converter;

    @Before
    public void setUp() {
        converter = new MagentaCompositeConverter<>();
        // The converter implements LifeCycle, so we start it before using it.
        converter.start();
    }

    /**
     * Verify that the life‑cycle methods work as specified by the {@link ch.qos.logback.core.spi.LifeCycle}
     * interface.
     */
    @Test
    public void testLifeCycleStartStop() {
        assertTrue("Converter should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());

        // Restart to ensure it can be started again
        converter.start();
        assertTrue("Converter should be started after a second start()", converter.isStarted());
    }

    /**
     * The overridden method must always return the magenta foreground ANSI escape code,
     * regardless of the event (including a {@code null} event).
     */
    @Test
    public void testGetForegroundColorCodeWithNonNullEvent() {
        String code = converter.getForegroundColorCode(new Object());
        assertNotNull("Color code must not be null", code);
        assertEquals("Color code must be the magenta constant",
                ANSIConstants.MAGENTA_FG, code);
    }

    @Test
    public void testGetForegroundColorCodeWithNullEvent() {
        String code = converter.getForegroundColorCode(null);
        assertNotNull("Color code must not be null even for a null event", code);
        assertEquals("Color code must be the magenta constant even for a null event",
                ANSIConstants.MAGENTA_FG, code);
    }

    /**
     * {@link ForegroundCompositeConverterBase#transform(Object, String)} is protected.
     * Using reflection we can verify that it wraps the supplied string with the
     * magenta ANSI code returned by {@code getForegroundColorCode}.
     *
     * Typical use‑case: a child converter produces the raw text (e.g. "msg") and
     * the composite converter decorates it.
     *
     * Edge‑case: the input string is empty or {@code null}. The implementation
     * should still prepend the colour code (and safely handle a {@code null}
     * input string).
     */
    @Test
    public void testTransformWrapsInputWithMagentaCode() throws Exception {
        Method transformMethod = MagentaCompositeConverter.class
                .getSuperclass()          // ForegroundCompositeConverterBase
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        // Normal (non‑empty) input
        String result = (String) transformMethod.invoke(converter, new Object(), "payload");
        assertNotNull("Result must not be null", result);
        assertTrue("Result must start with the magenta ANSI code",
                result.startsWith(ANSIConstants.MAGENTA_FG));
        assertTrue("Result must contain the original payload",
                result.contains("payload"));

        // Empty string input
        String emptyResult = (String) transformMethod.invoke(converter, new Object(), "");
        assertNotNull("Result for empty input must not be null", emptyResult);
        assertTrue("Result for empty input must start with the magenta ANSI code",
                emptyResult.startsWith(ANSIConstants.MAGENTA_FG));
        assertEquals("Result for empty input should be just the colour code (no payload)",
                ANSIConstants.MAGENTA_FG, emptyResult);

        // Null input – the implementation should treat it as an empty string
        String nullResult = (String) transformMethod.invoke(converter, new Object(), null);
        assertNotNull("Result for null input must not be null", nullResult);
        assertTrue("Result for null input must start with the magenta ANSI code",
                nullResult.startsWith(ANSIConstants.MAGENTA_FG));
        // When the incoming string is null the safest expectation is that the
        // method returns only the colour prefix (no trailing payload).
        assertEquals("Result for null input should be just the colour code",
                ANSIConstants.MAGENTA_FG, nullResult);
    }

    /**
     * Verify that the converter gracefully handles a {@code null} child converter.
     * According to the contract of {@link ch.qos.logback.core.pattern.CompositeConverter},
     * if no child is set the {@code convert} method should simply return {@code null}
     * (or the raw input when {@code transform} is called directly). This test ensures
     * no {@NullPointerException} is thrown.
     */
    @Test
    public void testConvertWithNoChildConverter() {
        // Ensure no child converter is set
        converter.setChildConverter(null);

        // The convert method is public, so we can invoke it directly.
        String output = converter.convert(new Object());
        assertNull("convert() should return null when no child converter is configured", output);
    }
}
