package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BoldMagentaCompositeConverterTest {

    private BoldMagentaCompositeConverter<Object> converter;

    @Before
    public void setUp() {
        converter = new BoldMagentaCompositeConverter<>();
    }

    /**
     * Verify the LifeCycle contract: the converter is not started
     * before {@code start()}, becomes started afterwards and is
     * no longer started after {@code stop()}.
     */
    @Test
    public void testLifeCycle() {
        assertFalse("Converter should be stopped initially", converter.isStarted());

        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    /**
     * The protected {@code getForegroundColorCode} method must return the
     * concatenation of the bold and magenta ANSI constants.
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        Method method = BoldMagentaCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String code = (String) method.invoke(converter, new Object());
        assertEquals("Foreground color code must be BOLD + MAGENTA_FG",
                ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, code);
    }

    /**
     * When a child converter is present, {@code convert()} must wrap the
     * child's output with the colour code and a reset (DEFAULT) code.
     */
    @Test
    public void testConvertWithChild() {
        // simple child that returns a deterministic string
        class SimpleChild extends Converter<Object> {
            @Override
            public String convert(Object event) {
                return "payload";
            }
        }

        converter.setChildConverter(new SimpleChild());
        converter.start();

        String result = converter.convert(new Object());

        String expected = ANSIConstants.BOLD
                + ANSIConstants.MAGENTA_FG
                + "payload"
                + ANSIConstants.DEFAULT;

        assertEquals("Converted string should be wrapped with bold‑magenta and reset codes",
                expected, result);
    }

    /**
     * The converter should gracefully handle a {@code null} event.
     * The colour code does not depend on the event, therefore the
     * output must be identical to the non‑null case.
     */
    @Test
    public void testConvertWithNullEvent() {
        class SimpleChild extends Converter<Object> {
            @Override
            public String convert(Object event) {
                return "nullEvent";
            }
        }

        converter.setChildConverter(new SimpleChild());
        converter.start();

        String result = converter.convert(null);

        String expected = ANSIConstants.BOLD
                + ANSIConstants.MAGENTA_FG
                + "nullEvent"
                + ANSIConstants.DEFAULT;

        assertEquals("Conversion with null event must still wrap the child output",
                expected, result);
    }

    /**
     * If no child converter is configured, {@code convert()} must return
     * {@code null}. This mirrors the behaviour of the base class when the
     * downstream conversion chain is absent.
     */
    @Test
    public void testConvertWithoutChild() {
        converter.start();
        assertNull("Convert should return null when no child converter is set",
                converter.convert(new Object()));
    }

    /**
     * The protected {@code transform()} method (inherited from the base class)
     * should delegate to {@code getForegroundColorCode()} and append the
     * reset code. We invoke it via reflection to verify the exact string
     * produced for an arbitrary input.
     */
    @Test
    public void testTransformMethod() throws Exception {
        // Obtain the protected method from the superclass
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String input = "inner";
        String transformed = (String) transformMethod.invoke(converter, new Object(), input);

        String expected = ANSIConstants.BOLD
                + ANSIConstants.MAGENTA_FG
                + input
                + ANSIConstants.DEFAULT;

        assertEquals("Transform must wrap input with colour code and reset",
                expected, transformed);
    }
}
