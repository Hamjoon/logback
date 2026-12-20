package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BoldCyanCompositeConverterTest {

    /**
     * Verify that the foreground colour code is always the concatenation of the
     * BOLD and CYAN_FG constants, regardless of the event supplied (including {@code null}).
     */
    @Test
    public void getForegroundColorCodeShouldReturnBoldCyanForAnyEvent() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        // Normal (non‑null) event
        String code = converter.getForegroundColorCode(new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG, code);

        // Null event – the implementation does not use the event, so it must behave the same
        String nullCode = converter.getForegroundColorCode(null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG, nullCode);
    }

    /**
     * Ensure the life‑cycle methods work as defined in {@link DynamicConverter}.
     * The converter should report {@code true} after {@code start()} and {@code false}
     * after {@code stop()}.
     */
    @Test
    public void lifeCycleStartStopBehaviour() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        // Initially not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // After start()
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // After stop()
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * Verify that setting an option list does not influence the colour code.
     * This also indirectly tests that {@code getFirstOption()} works without throwing.
     */
    @Test
    public void optionListDoesNotAffectColourCode() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        List<String> options = Collections.singletonList("unusedOption");
        converter.setOptionList(options);

        // The first option should be the one we set
        assertEquals("unusedOption", converter.getFirstOption());

        // Colour code must remain unchanged
        String code = converter.getForegroundColorCode(new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG, code);
    }

    /**
     * Verify that the converter correctly stores and returns a {@link Context}
     * instance via the {@link ContextAware} contract.
     */
    @Test
    public void contextAwareSetGetContext() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        // Create a minimal stub Context implementation (no mocking, just an anonymous class)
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

        // Initially no context
        assertNull(converter.getContext());

        // Set and retrieve
        converter.setContext(dummyContext);
        assertSame("Returned context should be the one that was set", dummyContext, converter.getContext());
    }

    /**
     * The {@code toString()} implementation in the superclass should never return {@code null}
     * and should contain the simple class name. This test guards against accidental regression.
     */
    @Test
    public void toStringNeverNullAndContainsClassName() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        String description = converter.toString();

        assertNotNull("toString() must never return null", description);
        assertTrue("toString() should contain the simple class name",
                description.contains(BoldCyanCompositeConverter.class.getSimpleName()));
    }
}
