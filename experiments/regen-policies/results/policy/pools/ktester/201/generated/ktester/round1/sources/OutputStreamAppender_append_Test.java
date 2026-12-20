package ch.qos.logback.core;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.io.ByteArrayOutputStream;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
// import ch.qos.logback.core.layout.LayoutBase;
import java.io.OutputStream;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_append_Test {

    private static Context context;

    private TestAppender<Object> appender;

    private Object testEvent;

    /**
     * Simple concrete appender that records calls to {@code subAppend}.
     */
    private static class TestAppender<E> extends OutputStreamAppender<E> {

        boolean subAppendInvoked = false;

        E receivedEvent = null;

        @Override
        protected void subAppend(E event) {
            subAppendInvoked = true;
            receivedEvent = event;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Shared context for all tests – mimics the real Logback environment.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh appender and event for each test to avoid cross‑test contamination.
        appender = new TestAppender<>();
        appender.setContext(context);
        // OutputStreamAppender requires a non‑null OutputStream before it can start.
        appender.setOutputStream(new ByteArrayOutputStream());
        // ---- FIX START ----
        // OutputStreamAppender also requires a non‑null Encoder.  We provide a
        // LayoutWrappingEncoder with a trivial layout that produces an empty
        // string.  This satisfies the start‑up contract without affecting the
        // behaviour we are testing (the encoder is never used because we
        // override subAppend).
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(context);
        encoder.setLayout(new LayoutBase<>() {

            @Override
            public String doLayout(Object event) {
                // No actual formatting needed for these tests.
                return "";
            }
        });
        appender.setEncoder(encoder);
        // ---- FIX END ----
        // any non‑null event object
        testEvent = new Object();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to free resources.
        if (appender.isStarted()) {
            appender.stop();
        }
        appender = null;
        testEvent = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up beyond the static context.
        context = null;
    }

    /**
     * Supplies a mix of non‑null and null events for the parameterized test above.
     */
    private static Stream<Arguments> startedEventProvider() {
        return Stream.of(// non‑null string event
        Arguments.of("test-event-2"), // explicit null event
        Arguments.of((Object) null));
    }

    @Test
    @DisplayName("append() does nothing when the appender is not started")
    void whenNotStarted_appendDoesNothing() {
        // GIVEN – the appender has NOT been started (default state)
        assertFalse(appender.isStarted(), "Appender should be stopped initially");
        // WHEN
        appender.append(testEvent);
        // THEN – subAppend must not have been called
        assertFalse(appender.subAppendInvoked, "subAppend must not be invoked when not started");
        assertNull(appender.receivedEvent, "No event should be recorded");
    }

    @Test
    @DisplayName("append() delegates to subAppend when the appender is started")
    void whenStarted_appendDelegatesToSubAppend() {
        // GIVEN – start the appender (requires a context, an OutputStream and an Encoder)
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // WHEN
        appender.append(testEvent);
        // THEN – subAppend must have been called exactly once with the same event
        assertTrue(appender.subAppendInvoked, "subAppend should have been invoked");
        assertSame(testEvent, appender.receivedEvent, "The event passed to subAppend must be the original event");
    }

    /**
     * Parameterized test that verifies the behaviour of {@code append}
     * when the appender is started and receives different kinds of events,
     * including {@code null}.
     */
    @ParameterizedTest(name = "append(started) with event: {0}")
    @MethodSource("startedEventProvider")
    @DisplayName("append() forwards any event (including null) when started")
    void whenStarted_appendForwardsVariousEvents(Object event) {
        // GIVEN – start the appender
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // Reset flags in case the same appender instance is reused by the parameterized runner
        appender.subAppendInvoked = false;
        appender.receivedEvent = null;
        // WHEN
        appender.append(event);
        // THEN – subAppend must have been invoked exactly once with the supplied argument
        assertTrue(appender.subAppendInvoked, "subAppend should be invoked for any event when started");
        assertSame(event, appender.receivedEvent, "The event received by subAppend must be the same instance passed to append");
    }

    @Test
    @DisplayName("append() does nothing after the appender has been stopped")
    void whenStoppedAfterStart_appendDoesNothing() {
        // GIVEN – start then stop the appender
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started before stop");
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped after stop()");
        // WHEN
        appender.append("event-after-stop");
        // THEN – subAppend must not be called because the appender is no longer started
        assertFalse(appender.subAppendInvoked, "subAppend must not be invoked after the appender has been stopped");
        assertNull(appender.receivedEvent, "No event should be recorded after stop");
    }
}