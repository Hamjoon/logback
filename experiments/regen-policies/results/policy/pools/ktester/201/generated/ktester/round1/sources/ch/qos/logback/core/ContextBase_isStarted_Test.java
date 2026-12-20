package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;

class ContextBase_isStarted_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the simple state checks
        context = null;
    }

    @Test
    void shouldReturnFalseWhenNeverStarted() {
        // given – a freshly created ContextBase (handled in @BeforeEach)
        // when
        boolean started = context.isStarted();
        // then
        assertFalse(started, "A newly created ContextBase must not be started");
    }

    @Test
    void shouldReturnTrueAfterStart() {
        // given – a freshly created ContextBase (handled in @BeforeEach)
        // when
        // invoke the public start method
        context.start();
        boolean started = context.isStarted();
        // then
        assertTrue(started, "ContextBase should report started after start() is called");
    }

    @Test
    void shouldReturnFalseAfterStop() {
        // given – a started ContextBase
        context.start();
        assertTrue(context.isStarted(), "Pre‑condition failed: context should be started");
        // when
        // invoke the public stop method
        context.stop();
        boolean started = context.isStarted();
        // then
        assertFalse(started, "ContextBase should report not started after stop() is called");
    }

    /**
     * Group: multipleStarts
     * <p>
     * Invoking {@code start()} multiple times must keep the context in the started state.
     */
    @Test
    void shouldRemainStartedAfterMultipleStarts() {
        // when – start twice
        context.start();
        // second call should be idempotent
        context.start();
        // then
        assertTrue(context.isStarted(), "ContextBase must stay started after multiple start() invocations");
    }

    /**
     * Group: stopWithoutStart
     * <p>
     * Calling {@code stop()} on a never‑started context must leave it not started.
     */
    @Test
    void shouldStayNotStartedWhenStopCalledBeforeStart() {
        // when
        // stop without a prior start
        context.stop();
        boolean started = context.isStarted();
        // then
        assertFalse(started, "ContextBase must remain not started when stop() is called before start()");
    }

    /**
     * Group: concurrentStart
     * <p>
     * When {@code start()} is executed in a separate thread, the volatile flag must become
     * visible to the main thread; {@code isStarted()} should eventually return {@code true}.
     */
    @Test
    void shouldBecomeStartedWhenStartExecutedConcurrently() throws Exception {
        // given – an executor to run start() in another thread
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            // when – submit start() and wait for completion
            Future<?> future = executor.submit(() -> context.start());
            // ensure start() finished
            future.get(2, TimeUnit.SECONDS);
            // then – the volatile flag should be visible
            assertTrue(context.isStarted(), "ContextBase must report started after start() executed in another thread");
        } finally {
            executor.shutdownNow();
        }
    }
}
