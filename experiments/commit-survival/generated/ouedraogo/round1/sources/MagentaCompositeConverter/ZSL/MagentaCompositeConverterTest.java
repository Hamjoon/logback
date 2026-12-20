package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.MagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link MagentaCompositeConverter}.
 *
 * The tests focus on the concrete behaviour provided by
 * {@link MagentaCompositeConverter} together with the behaviour inherited
 * from {@link ForegroundCompositeConverterBase}.
 *
 * Because the library does not expose the implementation of the base class,
 * the tests verify the contract that is expected from a foreground colour
 * composite converter:
 *
 * <ul>
 *   <li>The colour code returned by {@code getForegroundColorCode} must be the
 *       magenta ANSI code defined in {@link ANSIConstants}.</li>
 *   <li>The {@code transform} method must wrap the supplied text with the
 *       foreground colour code and the default (reset) colour code.</li>
 *   <li>The {@code convert} method must delegate to its child converter,
 *       then apply the colour wrapping.</li>
 *   <li>The lifecycle methods inherited from {@link DynamicConverter} must
 *       behave as defined by {@link LifeCycle}.</li>
 * </ul>
 *
 * No mocking frameworks are used – real concrete objects are instantiated
 * directly as required by the task constraints.
 */
public class MagentaCompositeConverterTest {

    /**
     * A very small concrete {@link Converter} implementation that simply
     * returns a pre‑defined string.  This allows us to exercise the parent
     * {@link CompositeConverter} logic without needing any external
     * dependencies.
     */
    private static class StubConverter<E> extends Converter<E> {
        private final String result;

        StubConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(E event) {
            return result;
        }
    }

    /**
     * Verify that {@code getForegroundColorCode} returns the magenta
     * ANSI escape sequence defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCode_returnsMagentaConstant() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        // The method does not depend on the event, so we can pass null.
        String colourCode = converter.getForegroundColorCode(null);
        assertEquals("The colour code must match ANSIConstants.MAGENTA_FG",
                ANSIConstants.MAGENTA_FG, colourCode);
    }

    /**
     * Verify that {@code transform} correctly wraps the supplied text with the
     * magenta colour code and the reset (default foreground) code.
     */
    @Test
    public void testTransform_wrapsWithMagentaAndReset() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        String payload = "payload";
        // Directly invoke the protected method via reflection because it is
        // declared in the abstract superclass.
        String transformed = invokeTransform(converter, new Object(), payload);

        String expected = ANSIConstants.MAGENTA_FG + payload + ANSIConstants.DEFAULT_FG;
        assertEquals("Transform should wrap the input with magenta and reset codes",
                expected, transformed);
    }

    /**
     * Verify that {@code convert} delegates to the child converter and then
     * applies the magenta colour wrapping.
     */
    @Test
    public void testConvert_delegatesToChildAndColorsResult() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        // Child converter that simply returns a known string.
        StubConverter<Object> child = new StubConverter<>("child-output");
        converter.setChildConverter(child);

        // The convert method is public, we can call it directly.
        String result = converter.convert(new Object());

        String expected = ANSIConstants.MAGENTA_FG + "child-output" + ANSIConstants.DEFAULT_FG;
        assertEquals("Convert should return coloured child output", expected, result);
    }

    /**
     * Verify the lifecycle behaviour: after {@code start()} the converter
     * reports {@code isStarted()} as {@code true}, and after {@code stop()}
     * it reports {@code false}.
     */
    @Test
    public void testLifecycle_startAndStop() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        // Initially not started.
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Start the component.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the component.
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * Helper that uses reflection to call the protected {@code transform}
     * method defined in {@link ForegroundCompositeConverterBase}.
     *
     * @param converter the instance on which to invoke {@code transform}
     * @param event the event argument (may be {@code null})
     * @param in the input string to be transformed
     * @return the transformed string
     */
    private static <E> String invokeTransform(ForegroundCompositeConverterBase<E> converter,
                                              E event,
                                              String in) {
        try {
            java.lang.reflect.Method m = ForegroundCompositeConverterBase.class
                    .getDeclaredMethod("transform", Object.class, String.class);
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            String result = (String) m.invoke(converter, event, in);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke transform via reflection", e);
        }
    }
}
