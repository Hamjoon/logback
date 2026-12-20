package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.spi.ContextAware;


import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link YellowCompositeConverter}.
 *
 * The tests focus on the behaviour introduced by {@link ForegroundCompositeConverterBase},
 * i.e. that the colour code returned by {@link YellowCompositeConverter#getForegroundColorCode(Object)}
 * is applied around the output of a child {@link Converter}.
 *
 * No external mocking frameworks are used – a minimal concrete {@link Converter}
 * implementation is provided locally.
 */
public class YellowCompositeConverterTest {

    /**
     * Simple {@link Converter} that returns a constant string.
     */
    private static class ConstantConverter extends Converter<Object> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * Sub‑class of {@link YellowCompositeConverter} that exposes the protected
     * {@code transform} method for direct testing.
     */
    private static class TestableYellowCompositeConverter extends YellowCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            // delegate to the super implementation – this is the method under test
            return super.getForegroundColorCode(event);
        }

        /** expose the protected {@code transform} method */
        public String callTransform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    private TestableYellowCompositeConverter converter;
    private Object dummyEvent; // the concrete type of the event is irrelevant for colour handling

    @Before
    public void setUp() {
        converter = new TestableYellowCompositeConverter();
        dummyEvent = new Object();
    }

    /**
     * Verify that the colour code supplied by {@code getForegroundColorCode}
     * is exactly the yellow foreground ANSI escape sequence.
     */
    @Test
    public void testGetForegroundColorCode_returnsYellowCode() {
        String code = converter.getForegroundColorCode(dummyEvent);
        assertEquals("The colour code must match ANSIConstants.YELLOW_FG",
                ANSIConstants.YELLOW_FG, code);
    }

    /**
     * The {@code transform} method should wrap the supplied text with the colour
     * start code and a reset (default foreground) code.
     */
    @Test
    public void testTransformWrapsInputWithAnsiCodes() {
        String inner = "inner text";
        String result = converter.callTransform(dummyEvent, inner);

        // Expected pattern: YELLOW_FG + inner + DEFAULT_FG
        String expectedPrefix = ANSIConstants.YELLOW_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_FG;

        assertTrue("Result must start with the yellow foreground code", result.startsWith(expectedPrefix));
        assertTrue("Result must end with the default foreground reset code", result.endsWith(expectedSuffix));
        assertTrue("Result must contain the original inner text", result.contains(inner));
    }

    /**
     * When a child converter is attached, {@code convert} must delegate to the child,
     * then colour‑wrap the child output.
     */
    @Test
    public void testConvertUsesChildConverterAndAppliesColour() {
        // child that returns a known constant
        Converter<Object> child = new ConstantConverter("CHILD_OUTPUT");
        converter.setChildConverter(child);

        String result = converter.convert(dummyEvent);

        // The result must contain the child output exactly once
        assertEquals("Result must be a single coloured block",
                ANSIConstants.YELLOW_FG + "CHILD_OUTPUT" + ANSIConstants.DEFAULT_FG,
                result);
    }

    /**
     * If no child converter is set, {@code convert} should return {@code null}
     * (the default behaviour of {@link CompositeConverter} when the child is missing).
     */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        // Ensure no child is set
        converter.setChildConverter(null);
        String result = converter.convert(dummyEvent);
        assertNull("Without a child converter, convert should return null", result);
    }

    /**
     * The converter implements {@link LifeCycle}. Starting and stopping it must
     * correctly toggle the {@code isStarted()} flag.
     */
    @Test
    public void testLifeCycleStartStop() {
        // Initially not started
        assertFalse("Converter must be stopped initially", ((LifeCycle) converter).isStarted());

        // Start it
        ((LifeCycle) converter).start();
        assertTrue("Converter must be started after start()", ((LifeCycle) converter).isStarted());

        // Stop it
        ((LifeCycle) converter).stop();
        assertFalse("Converter must be stopped after stop()", ((LifeCycle) converter).isStarted());
    }

    /**
     * Verify that the converter can be associated with a {@link Context}
     * without throwing exceptions. The actual {@link Context} implementation
     * is not needed for colour handling, so we use a minimal stub.
     */
    @Test
    public void testContextAwareSetAndGetContext() {
        Context stubContext = new Context() {
            // all methods are default/no‑op for the purpose of this test
            @Override public String getName() { return "stub"; }
            @Override public void setName(String name) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        ((ContextAware) converter).setContext(stubContext);
        assertSame("The context retrieved must be the one that was set", stubContext,
                ((ContextAware) converter).getContext());
    }
}
