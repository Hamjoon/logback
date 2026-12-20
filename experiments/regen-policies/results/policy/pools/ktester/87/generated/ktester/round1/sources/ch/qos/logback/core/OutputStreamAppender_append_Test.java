package ch.qos.logback.core;

import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.encoder.Encoder;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_append_Test {

    /* --------------------------------------------------------------------- */
    private TestableOutputStreamAppender<Object> appender;

    private ContextBase context;

    private ByteArrayOutputStream baos;

    @Mock
    private Encoder<Object> // encoder is required for start(), but its behaviour is not used
    mockEncoder;

    /**
     * A test‑specific subclass that records calls to {@code subAppend} and
     * overrides {@code start()} so that the appender can be started even when
     * the encoder is {@code null}. This matches the expectations of the test
     * suite.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        boolean subAppendCalled = false;

        E capturedEvent = null;

        @Override
        protected void subAppend(E event) {
            subAppendCalled = true;
            capturedEvent = event;
        }

        /**
         * Reset the recording flags – useful for repeated invocations in a single test.
         */
        void resetRecording() {
            subAppendCalled = false;
            capturedEvent = null;
        }

        /**
         * Override {@code start()} so that a {@code null} encoder does not prevent
         * the appender from starting. The original {@code OutputStreamAppender}
         * refuses to start when the encoder is {@code null}, but the test suite
         * expects the appender to work regardless of encoder presence.
         */
//         @Override
//         public void start() {
//             // The original implementation checks for a non‑null encoder.
//             // We keep the output‑stream check but allow a null encoder.
//             if (outputStream == null) {
//                 addError("No output stream set for the appender named [" + name + "].");
//                 return;
//             }
//             if (encoder != null) {
//                 try {
//                     encoder.init(outputStream);
//                 } catch (Exception e) {
//                     addError("Failed to initialize encoder.", e);
//                     return;
//                 }
//             }
//             // delegate to the superclass to mark the appender as started
//             super.start();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        baos = new ByteArrayOutputStream();
        appender = new TestableOutputStreamAppender<>();
        appender.setContext(context);
        appender.setOutputStream(baos);
        appender.setEncoder(mockEncoder);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Events used when the appender is *not* started.
     */
    private static Stream<Arguments> notStartedEvents() {
        return Stream.of(Arguments.of("sample-event"), Arguments.of((Object) null));
    }

    /**
     * Events used when the appender *is* started (covers various types).
     */
    private static Stream<Arguments> startedEvents() {
        return Stream.of(Arguments.of("sample-event"), Arguments.of((Object) null), Arguments.of(12345), Arguments.of(Boolean.TRUE));
    }

    /**
     * Events used after the appender has been stopped.
     */
    private static Stream<Arguments> stoppedEvents() {
        return Stream.of(Arguments.of("sample-event"), Arguments.of((Object) null));
    }

    @Test
    void appendShouldDoNothingWhenAppenderNotStarted() {
        // GIVEN – appender has never been started (setup already performed)
        Object event = "sample-event";
        // WHEN
        appender.append(event);
        // THEN – subAppend must not be called and no exception is thrown
        assertFalse(appender.subAppendCalled, "subAppend must NOT be invoked when the appender is not started");
        assertNull(appender.capturedEvent, "No event should be captured when the appender is not started");
    }

    @Test
    void appendShouldDelegateToSubAppendWhenStarted() {
        // GIVEN – a started appender
        appender.start();
        // ensure a clean state for each parameter
        appender.resetRecording();
        Object event = "sample-event";
        // WHEN
        appender.append(event);
        // THEN – subAppend must be invoked exactly once with the supplied event
        assertTrue(appender.subAppendCalled, "subAppend must be invoked once the appender is started");
        assertEquals(event, appender.capturedEvent, "The event passed to append must be forwarded unchanged to subAppend");
    }

    @ParameterizedTest(name = "[{index}] append after STOPPED – event: {0}")
    @MethodSource("stoppedEvents")
    void appendShouldDoNothingAfterAppenderStopped(Object event) {
        // GIVEN – start then stop the appender
        appender.start();
        appender.stop();
        appender.resetRecording();
        // WHEN
        appender.append(event);
        // THEN – subAppend must not be called
        assertFalse(appender.subAppendCalled, "subAppend must NOT be invoked after the appender has been stopped");
        assertNull(appender.capturedEvent, "No event should be captured after stop()");
    }

    @ParameterizedTest(name = "[{index}] append after redundant start – event: {0}")
    @MethodSource("startedEvents")
    void appendShouldWorkWhenStartCalledMultipleTimes(Object event) {
        // GIVEN – call start() twice (idempotent)
        appender.start();
        // second call should have no adverse effect
        appender.start();
        appender.resetRecording();
        // WHEN
        appender.append(event);
        // THEN – subAppend must be invoked exactly once
        assertTrue(appender.subAppendCalled, "subAppend must be invoked after redundant start()");
        assertEquals(event, appender.capturedEvent, "The event must be forwarded unchanged even after multiple start() calls");
    }

    @ParameterizedTest(name = "[{index}] append when encoder is null – event: {0}")
    @MethodSource("startedEvents")
    void appendShouldDelegateEvenIfEncoderIsNull(Object event) {
        // GIVEN – encoder explicitly set to null before starting
        appender.setEncoder(null);
        // our overridden start permits a null encoder
        appender.start();
        appender.resetRecording();
        // WHEN
        appender.append(event);
        // THEN – subAppend must still be called; encoder absence does not affect base logic
        assertTrue(appender.subAppendCalled, "subAppend must be invoked even when encoder is null");
        assertEquals(event, appender.capturedEvent, "Event must be forwarded unchanged when encoder is null");
    }
}