package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.MagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link MagentaCompositeConverter}.
 *
 * <p>Because {@code MagentaCompositeConverter} only overrides the
 * {@code getForegroundColorCode} method (which is {@code protected}) we
 * use reflection to invoke it directly.  The tests also verify that the
 * method behaves correctly when the supplied event is {@code null}
 * (the implementation does not use the event value).</p>
 *
 * <p>The test suite also checks the interaction with the parent class
 * {@link ForegroundCompositeConverterBase} by exercising the {@code transform}
 * method through a concrete subclass that exposes it.  This gives us
 * confidence that the colour‑wrapping logic defined in the base class
 * works together with the magenta colour code supplied by this class.</p>
 */
public class MagentaCompositeConverterTest {

    /**
     * Helper subclass that makes the {@code transform} method of
     * {@link ForegroundCompositeConverterBase} visible for testing.
     */
    private static class TestableMagentaCompositeConverter<E> extends MagentaCompositeConverter<E> {
        @Override
        public String convert(E event) {
            // Use the default implementation from CompositeConverter.
            // It will call {@code transform} on the child output if a child is set.
            return super.convert(event);
        }

        /** Expose the protected {@code transform} method for direct testing. */
        public String invokeTransform(E event, String input) {
            return super.transform(event, input);
        }
    }

    /**
     * Simple concrete {@link Converter} implementation used as a child
     * converter.  It returns a fixed string regardless of the event.
     */
    private static class FixedStringConverter<E> extends Converter<E> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(E event) {
            return fixed;
        }
    }

    /**
     * Verify that {@code getForegroundColorCode} returns the magenta ANSI
     * escape code defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCodeReturnsMagenta() throws Exception {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        // The method is protected; use reflection to call it.
        Method method = MagentaCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Normal (non‑null) event
        String result = (String) method.invoke(converter, new Object());
        assertEquals("The colour code should be the magenta foreground constant",
                ANSIConstants.MAGENTA_FG, result);

        // Null event – implementation should ignore the argument
        String nullResult = (String) method.invoke(converter, (Object) null);
        assertEquals("The colour code should be the same even when the event is null",
                ANSIConstants.MAGENTA_FG, nullResult);
    }

    /**
     * Ensure that the {@code transform} method (implemented in the base class)
     * correctly wraps the supplied string with the magenta colour code and the
     * reset code.
     *
     * The expected format is:
     *   <magenta‑code> + input + ANSIConstants.DEFAULT_FG
     */
    @Test
    public void testTransformWrapsWithMagentaCodes() {
        TestableMagentaCompositeConverter<Object> converter = new TestableMagentaCompositeConverter<>();

        String payload = "payload";
        String transformed = converter.invokeTransform(new Object(), payload);

        String expected = ANSIConstants.MAGENTA_FG + payload + ANSIConstants.DEFAULT_FG;
        assertEquals("Transform should wrap the input with magenta and reset codes", expected, transformed);
    }

    /**
     * Integration‑style test that the whole conversion chain works:
     * a child converter producing a known string should be wrapped by the
     * magenta colour codes when {@code convert} is invoked.
     */
    @Test
    public void testConvertUsesChildConverterAndAppliesMagenta() {
        TestableMagentaCompositeConverter<Object> converter = new TestableMagentaCompositeConverter<>();

        // Set a simple child converter that returns a fixed value.
        FixedStringConverter<Object> child = new FixedStringConverter<>("child-output");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        String expected = ANSIConstants.MAGENTA_FG + "child-output" + ANSIConstants.DEFAULT_FG;
        assertEquals("convert() should delegate to child and wrap with magenta codes", expected, result);
    }

    /**
     * Verify that calling {@code convert} without a child converter does not
     * throw an exception and simply returns the colour code without payload.
     * This is an edge case where the internal child is {@code null}.
     */
    @Test
    public void testConvertWithoutChildConverter() {
        TestableMagentaCompositeConverter<Object> converter = new TestableMagentaCompositeConverter<>();

        // No child set – the base class should handle a null child gracefully.
        String result = converter.convert(new Object());

        // When there is no child, the base implementation usually returns just
        // the colour code followed by the reset code (i.e. an empty payload).
        String expected = ANSIConstants.MAGENTA_FG + "" + ANSIConstants.DEFAULT_FG;
        assertEquals("convert() with no child should return only the colour wrappers", expected, result);
    }

    /**
     * Confirm that the converter respects the lifecycle contract:
     * after {@code start()} the converter reports {@code isStarted()} as true,
     * and after {@code stop()} it reports false.
     */
    @Test
    public void testLifecycleMethods() {
        TestableMagentaCompositeConverter<Object> converter = new TestableMagentaCompositeConverter<>();

        // Initially stopped
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Start it
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop it
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * Verify that setting a {@link Context} does not interfere with colour
     * generation.  The context is part of the {@link LifeCycle}/{@link ContextAware}
     * contract but does not affect the magenta logic.
     */
    @Test
    public void testSetAndGetContext() {
        TestableMagentaCompositeConverter<Object> converter = new TestableMagentaCompositeConverter<>();

        // Create a dummy Context implementation (using an anonymous class)
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        converter.setContext(dummyContext);
        assertSame("Context retrieved should be the one that was set", dummyContext, converter.getContext());
    }
}
