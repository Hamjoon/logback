package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AppenderBase_stop_Test {

    private TestAppender appender;

    /**
     * A tiny concrete implementation AppenderBase_stop_Test{@link AppenderBase} used only for testing.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: this test does not need to actually append anything.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but mirrors the pattern.
        appender = null;
    }

    @Test
    void stopShouldResetStartedFlag() {
        // GIVEN: the appender has been started
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started after start()");
        // WHEN: stop() is invoked
        appender.stop();
        // THEN: the started flag must be false
        assertFalse(appender.isStarted(), "Appender should not be started after stop()");
    }

    /* --------------------------------------------------------------
     *  1. stop() without a prior start()
     * -------------------------------------------------------------- */
    @Test
    void stopWithoutPriorStartLeavesStartedFalse() {
        // GIVEN: a freshly created appender (started == false)
        assertFalse(appender.isStarted(), "Appender should initially be not started");
        // WHEN: stop() is called
        appender.stop();
        // THEN: flag stays false and no exception is thrown
        assertFalse(appender.isStarted(), "Appender should remain not started after stop()");
    }

    /* --------------------------------------------------------------
     *  2. Multiple consecutive stop() calls
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 5, 10 })
    void multipleConsecutiveStopsAlwaysResultInNotStarted(int stopCalls) {
        // GIVEN: appender is not started
        assertFalse(appender.isStarted());
        // WHEN: stop() is invoked several times
        for (int i = 0; i < stopCalls; i++) {
            appender.stop();
        }
        // THEN: started flag is still false
        assertFalse(appender.isStarted(), "After " + stopCalls + " stop() calls the appender must be not started");
    }

    /* --------------------------------------------------------------
     *  3. Concurrent start() / stop() – stop should win
     * -------------------------------------------------------------- */
    @Test
    void concurrentStartAndStopResultsInStoppedState() throws Exception {
        // Use latches to orchestrate the race
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch stopLatch = new CountDownLatch(1);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        try {
            // Thread that starts the appender
            Future<?> startFuture = exec.submit(() -> {
                try {
                    // wait until both threads are ready
                    startLatch.await();
                    // set started = true
                    appender.start();
                } catch (InterruptedException ignored) {
                } finally {
                    // signal that start() has been attempted
                    stopLatch.countDown();
                }
            });
            // Thread that stops the appender
            Future<?> stopFuture = exec.submit(() -> {
                try {
                    // wait until both threads are ready
                    startLatch.await();
                    // set started = false
                    appender.stop();
                } catch (InterruptedException ignored) {
                }
            });
            // Release both threads simultaneously
            startLatch.countDown();
            // Wait for both actions to complete
            startFuture.get(2, TimeUnit.SECONDS);
            stopFuture.get(2, TimeUnit.SECONDS);
        } finally {
            exec.shutdownNow();
        }
        // THEN: the final state must be stopped (false)
        assertFalse(appender.isStarted(), "When start() and stop() run concurrently, stop() should leave the appender not started");
    }

    /* --------------------------------------------------------------
     *  4. Idempotence after a successful start
     * -------------------------------------------------------------- */
    @Test
    void stopIdempotentAfterStart() {
        // GIVEN: appender started
        appender.start();
        assertTrue(appender.isStarted());
        // WHEN: stop() called twice
        appender.stop();
        // second call – should be a no‑op
        appender.stop();
        // THEN: still not started
        assertFalse(appender.isStarted(), "After start() and two stop() calls the appender must be not started");
    }

    /* --------------------------------------------------------------
     *  5. Restart sequence (start‑stop‑start‑stop)
     * -------------------------------------------------------------- */
    @Test
    void startStopStartStopSequenceReflectsCorrectState() {
        // 1st start
        appender.start();
        assertTrue(appender.isStarted(), "After first start() the appender must be started");
        // 1st stop
        appender.stop();
        assertFalse(appender.isStarted(), "After first stop() the appender must be stopped");
        // 2nd start
        appender.start();
        assertTrue(appender.isStarted(), "After second start() the appender must be started again");
        // 2nd stop
        appender.stop();
        assertFalse(appender.isStarted(), "After second stop() the appender must be stopped again");
    }

    /* --------------------------------------------------------------
     *  6. stop() does not modify the name property
     * -------------------------------------------------------------- */
    @Test
    void stopDoesNotAlterName() {
        // GIVEN: a name is set
        String originalName = "myTestAppender";
        appender.setName(originalName);
        assertEquals(originalName, appender.getName());
        // WHEN: stop() is invoked (with or without prior start)
        appender.stop();
        // THEN: name stays unchanged
        assertEquals(originalName, appender.getName(), "The name of the appender must remain unchanged after stop()");
    }

    /* --------------------------------------------------------------
     *  7. stop() does not affect attached filters
     * -------------------------------------------------------------- */
    @Test
    void stopDoesNotChangeAttachedFilters(@Mock Filter<String> mockFilter1, @Mock Filter<String> mockFilter2) {
        // GIVEN: two filters attached
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        List<Filter<String>> before = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, before.size(), "Two filters should be attached before stop()");
        // WHEN: stop() is called
        appender.stop();
        // THEN: filter list size unchanged and same instances present
        List<Filter<String>> after = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, after.size(), "Filter list size must stay the same after stop()");
        assertTrue(after.containsAll(before), "All previously attached filters must still be present");
    }

    /* --------------------------------------------------------------
     *  8. Concurrent multiple stops – final state must be stopped
     * -------------------------------------------------------------- */
    @Test
    void manyConcurrentStopsResultInStoppedState() throws Exception {
        // Ensure the appender is started first so that stop() actually changes state
        appender.start();
        assertTrue(appender.isStarted());
        int threadCount = 20;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch go = new CountDownLatch(1);
        try {
            for (int i = 0; i < threadCount; i++) {
                exec.submit(() -> {
                    // signal readiness
                    ready.countDown();
                    try {
                        // wait for the go signal
                        go.await();
                        appender.stop();
                    } catch (InterruptedException ignored) {
                    }
                });
            }
            // Wait until all threads are ready
            ready.await();
            // Release them all at once
            go.countDown();
            // Give a small window for all stop() calls to finish
            exec.shutdown();
            assertTrue(exec.awaitTermination(2, TimeUnit.SECONDS), "All stop() threads should finish quickly");
        } finally {
            exec.shutdownNow();
        }
        // THEN: final state must be not started
        assertFalse(appender.isStarted(), "After many concurrent stop() invocations the appender must be stopped");
    }
}