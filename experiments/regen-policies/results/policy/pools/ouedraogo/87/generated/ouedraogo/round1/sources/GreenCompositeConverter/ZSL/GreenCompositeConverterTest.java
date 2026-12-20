package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link GreenCompositeConverter}.
 *
 * The tests focus on the behaviour inherited from {@link ForegroundCompositeConverterBase}
 * and the concrete implementation of {@link GreenCompositeConverter#getForegroundColorCode(Object)}.
 *
 * Because the super‑classes are abstract and contain protected methods, a small concrete
 * subclass is created inside the test suite to expose those members for verification.
 */
public class GreenCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that always returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(Object event) {
            return fixed;
        }
    }

    /**
     * Concrete subclass of {@link GreenCompositeConverter} that makes the protected
     * {@code getForegroundColorCode} and {@code transform} methods publicly accessible.
     */
    private static class ExposedGreenCompositeConverter extends GreenCompositeConverter<Object> {
        @Override
        public String convert(Object event) {
            // Use the real implementation from the super‑class.
            return super.convert(event);
        }

        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }

        public String exposeTransform(Object event, String input) {
            return super.transform(event, input);
        }
    }

    /**
     * Verify that {@code getForegroundColorCode} always returns the green ANSI escape code,
     * regardless of the supplied event (including {@code null}).
     */
    @Test
    public void testGetForegroundColorCodeAlwaysGreen() {
        ExposedGreenCompositeConverter converter = new ExposedGreenCompositeConverter();

        // The constant defined in ANSIConstants – we rely on the library's definition.
        String expected = ANSIConstants.GREEN_FG;

        assertEquals("Foreground colour code should be GREEN_FG for a non‑null event",
                expected, converter.exposeGetForegroundColorCode(new Object()));

        assertEquals("Foreground colour code should be GREEN_FG for a null event",
                expected, converter.exposeGetForegroundColorCode(null));
    }

    /**
     * The {@code transform} method (implemented in the abstract base class) should wrap the
     * supplied text with the foreground colour code and a reset code (ANSIConstants.DEFAULT).
     */
    @Test
    public void testTransformWrapsWithGreenAndReset() {
        ExposedGreenCompositeConverter converter = new ExposedGreenCompositeConverter();

        String payload = "sample text";
        String transformed = converter.exposeTransform(new Object(), payload);

        assertThat("Transformed text should start with the green colour code",
                transformed, Matchers.startsWith(ANSIConstants.GREEN_FG));

        assertThat("Transformed text should end with the default (reset) colour code",
                transformed, Matchers.endsWith(ANSIConstants.DEFAULT));

        // The payload must appear exactly once, sandwiched between the two codes.
        String expected = ANSIConstants.GREEN_FG + payload + ANSIConstants.DEFAULT;
        assertEquals("Transformed text should be exactly colour‑code + payload + reset", expected, transformed);
    }

    /**
     * When a child converter is set, {@code convert} must delegate to it and then wrap the
     * result with the green colour code and the reset code.
     */
    @Test
    public void testConvertDelegatesToChildAndAppliesColour() {
        ExposedGreenCompositeConverter converter = new ExposedGreenCompositeConverter();

        // Prepare a child that returns a known string.
        FixedStringConverter child = new FixedStringConverter("child-output");
        converter.setChildConverter(child);

        // Start the converter to satisfy the LifeCycle contract.
        converter.start();
        assertTrue("Converter should report started after start()", converter.isStarted());

        String result = converter.convert(new Object());

        // Verify colour wrapping.
        assertThat(result, Matchers.startsWith(ANSIConstants.GREEN_FG));
        assertThat(result, Matchers.endsWith(ANSIConstants.DEFAULT));
        assertThat(result, Matchers.containsString("child-output"));

        // Exact expected composition.
        String expected = ANSIConstants.GREEN_FG + "child-output" + ANSIConstants.DEFAULT;
        assertEquals("convert() should return the child output wrapped with green colour", expected, result);
    }

    /**
     * If no child converter is configured, {@code convert} should return {@code null}
     * (the default behaviour of the base class when the child is absent).
     */
    @Test
    public void testConvertReturnsNullWhenNoChild() {
        ExposedGreenCompositeConverter converter = new ExposedGreenCompositeConverter();

        // No child is set.
        converter.start();
        String result = converter.convert(new Object());

        assertNull("convert() should return null when no child converter is present", result);
    }

    /**
     * Verify the LifeCycle behaviour: after {@code stop()} the converter reports not started.
     */
    @Test
    public void testLifecycleStop() {
        ExposedGreenCompositeConverter converter = new ExposedGreenCompositeConverter();
        converter.start();
        assertTrue(converter.isStarted());

        converter.stop();
        assertFalse("Converter should report not started after stop()", converter.isStarted());
    }

    /**
     * Ensure that the converter can be attached to a Context without throwing exceptions.
     * The Context itself is not used in the current implementation, but the contract requires
     * the setter/getter to work.
     */
    @Test
    public void testContextAware() {
        ExposedGreenCompositeConverter converter = new ExposedGreenCompositeConverter();
        Context dummyContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public Context getContext() { return this; }
            @Override public void setContext(Context context) {}
        };

        // No exception should be thrown.
        converter.setContext(dummyContext);
        assertSame("getContext() should return the same instance that was set", dummyContext, converter.getContext());
    }
}
