package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link BlueCompositeConverter}.
 * <p>
 * The tests focus on the behaviour that is introduced by {@code BlueCompositeConverter}
 * (i.e. the blue foreground colour code) while exercising the inherited
 * {@code transform} and {@code convert} logic of the superclass hierarchy.
 * </p>
 */
public class BlueCompositeConverterTest {

    /** Simple event type used for the generic parameter of the converter. */
    private static class DummyEvent {
        // No fields needed – the converter does not inspect the event.
    }

    /** A child converter that returns a deterministic string. */
    private static class FixedStringConverter extends Converter<DummyEvent> {
        private final String payload;

        FixedStringConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(DummyEvent event) {
            return payload;
        }
    }

    /** Exposes the protected {@code transform} method for testing. */
    private static class TestableBlueCompositeConverter extends BlueCompositeConverter<DummyEvent> {
        @Override
        public String convert(DummyEvent event) {
            // Use the real implementation from CompositeConverter.
            return super.convert(event);
        }

        public String publicTransform(DummyEvent event, String in) {
            return super.transform(event, in);
        }

        /** Helper to set a child converter without using reflection. */
        public void setChild(Converter<DummyEvent> child) {
            super.setChildConverter(child);
        }
    }

    private TestableBlueCompositeConverter converter;
    private DummyEvent event;
    private FixedStringConverter child;

    @Before
    public void setUp() {
        converter = new TestableBlueCompositeConverter();
        event = new DummyEvent();
        child = new FixedStringConverter("inner-output");
        converter.setChild(child);
    }

    /**
     * Verifies that {@code getForegroundColorCode} returns the exact constant
     * defined in {@link ANSIConstants#BLUE_FG}.
     */
    @Test
    public void testGetForegroundColorCode_returnsBlueConstant() {
        String expected = ANSIConstants.BLUE_FG;
        String actual = converter.getForegroundColorCode(event);
        assertEquals("Foreground colour code must be BLUE_FG", expected, actual);
    }

    /**
     * Checks that {@code transform} wraps the supplied string with the blue colour
     * code and a reset code (as defined by {@link ANSIConstants#DEFAULT_FG}).
     * The exact format is not hard‑coded in this test; we only assert that the
     * result starts with the blue code, ends with the reset code and contains
     * the original payload.
     */
    @Test
    public void testTransformWrapsWithBlueAndReset() {
        String payload = "payload";
        String result = converter.publicTransform(event, payload);

        assertThat("Result should start with BLUE_FG", result, startsWith(ANSIConstants.BLUE_FG));
        assertThat("Result should end with DEFAULT_FG (reset)", result, endsWith(ANSIConstants.DEFAULT_FG));
        assertThat("Result should contain the original payload", result, containsString(payload));
    }

    /**
     * Ensures that {@code convert} delegates to the child converter and then
     * decorates the child output with the blue colour code.
     */
    @Test
    public void testConvertWrapsChildOutput() {
        String result = converter.convert(event);

        // child output must be present
        assertThat(result, containsString(child.convert(event)));

        // colour codes must be present
        assertThat(result, startsWith(ANSIConstants.BLUE_FG));
        assertThat(result, endsWith(ANSIConstants.DEFAULT_FG));
    }

    /**
     * Verifies that the converter respects the {@code LifeCycle} contract:
     * after calling {@code start()} the converter reports {@code isStarted()}
     * as {@code true}, and after {@code stop()} it reports {@code false}.
     */
    @Test
    public void testLifeCycleStartStop() {
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start should be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop should not be started", converter.isStarted());
    }

    /**
     * Confirms that setting an option list does not interfere with the colour
     * wrapping logic. The option list is stored in the superclass; we simply
     * set a dummy list and verify that conversion still produces a correctly
     * wrapped string.
     */
    @Test
    public void testOptionListDoesNotAffectColourWrapping() {
        List<String> dummyOptions = Collections.singletonList("ignoredOption");
        converter.setOptionList(dummyOptions);
        assertEquals("Option list should be stored", dummyOptions, converter.getOptionList());

        String result = converter.convert(event);
        assertThat(result, startsWith(ANSIConstants.BLUE_FG));
        assertThat(result, endsWith(ANSIConstants.DEFAULT_FG));
        assertThat(result, containsString(child.convert(event)));
    }

    /**
     * Checks that the {@code ContextAware} methods are delegated without throwing
     * exceptions. A minimal {@link Context} implementation is provided inline.
     */
    @Test
    public void testContextAwareMethods() {
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
        };

        // No exception should be thrown
        converter.setContext(dummyContext);
        assertSame("Context should be stored", dummyContext, converter.getContext());

        // The following calls are no‑ops but must not fail.
        converter.addInfo("info");
        converter.addWarn("warn");
        converter.addError("error");
    }

    /**
     * Verifies that {@code toString()} returns a non‑null value (the default
     * implementation from {@link Object} is acceptable). This ensures that the
     * method does not throw {@code NullPointerException} under normal usage.
     */
    @Test
    public void testToStringIsNonNull() {
        assertNotNull("toString() must not return null", converter.toString());
    }
}
