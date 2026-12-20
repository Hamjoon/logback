package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_stop_Test {

    private TestAppender appender;

    /**
     * Simple concrete subclass used only for testing the base class behaviour.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – not needed for the stop() tests
        }

        /**
         * Helper to explicitly mark the appender as started.
         */
        void startAppender() {
            // The {@code started} field is protected, so we can set it directly.
            this.started = true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but keeps the test clean.
        appender = null;
    }

    @Test
    @DisplayName("stop() clears the started flag")
    void stopShouldClearStartedFlag() {
        // given: the appender is started
        appender.startAppender();
        assertTrue(appender.isStarted(), "Precondition: appender must be started");
        // when: stop() is invoked
        appender.stop();
        // then: the started flag is cleared
        assertFalse(appender.isStarted(), "Appender should be marked as stopped");
    }

    @Test
    @DisplayName("stop() is idempotent")
    void stopIsIdempotent() {
        // given: the appender is started and then stopped once
        appender.startAppender();
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped after first stop()");
        // when: stop() is called again
        appender.stop();
        // then: the state remains stopped and no exception is thrown
        assertFalse(appender.isStarted(), "Appender should remain stopped after second stop()");
    }

    @Test
    @DisplayName("stop() on a newly created appender leaves started == false")
    void stopOnNeverStartedAppender() {
        // given: a freshly created appender (started defaults to false)
        assertFalse(appender.isStarted(), "Precondition: newly created appender must not be started");
        // when: stop() is invoked
        assertDoesNotThrow(() -> appender.stop(), "stop() must not throw on a never‑started appender");
        // then: flag stays false
        assertFalse(appender.isStarted(), "started flag must remain false");
    }

    @Test
    @DisplayName("stop() after start() resets the started flag")
    void stopAfterStartResetsFlag() {
        // given: appender started via public start() (which internally sets started = true)
        // using the real start() implementation
        appender.start();
        assertTrue(appender.isStarted(), "Precondition: appender must be started");
        // when: stop() is called
        appender.stop();
        // then: started flag is false
        assertFalse(appender.isStarted(), "started flag must be false after stop()");
    }

    @Test
    @DisplayName("multiple consecutive stop() calls keep started == false")
    void multipleStopsKeepFlagFalse() {
        // given: appender is started
        appender.startAppender();
        assertTrue(appender.isStarted());
        // when: stop() called three times in a row
        appender.stop();
        appender.stop();
        appender.stop();
        // then: flag stays false
        assertFalse(appender.isStarted(), "started flag must stay false after repeated stops");
    }

    @Test
    @DisplayName("stop() does not modify the appender name")
    void stopDoesNotChangeName() {
        // given: a custom name
        String customName = "myAppender";
        appender.setName(customName);
        assertEquals(customName, appender.getName());
        // when: stop() is invoked
        appender.stop();
        // then: name is unchanged
        assertEquals(customName, appender.getName(), "stop() must not alter the name property");
    }

    @Test
    @DisplayName("stop() does not affect attached filters")
    void stopDoesNotAffectFilters(@Mock Filter<String> mockFilter) {
        // given: a single mock filter attached
        appender.addFilter(mockFilter);
        List<Filter<String>> before = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, before.size(), "Precondition: one filter must be attached");
        // when: stop() is called
        appender.stop();
        // then: filter list is unchanged
        List<Filter<String>> after = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, after.size(), "Filter list size must remain unchanged after stop()");
        assertSame(mockFilter, after.get(0), "The same filter instance must remain attached");
    }

    @Test
    @DisplayName("start‑stop‑start‑stop sequence leaves started == false")
    void startStopStartStopSequence() {
        // first cycle
        appender.startAppender();
        assertTrue(appender.isStarted(), "First start must set flag true");
        appender.stop();
        assertFalse(appender.isStarted(), "First stop must clear flag");
        // second cycle
        appender.startAppender();
        assertTrue(appender.isStarted(), "Second start must set flag true");
        appender.stop();
        assertFalse(appender.isStarted(), "Second stop must clear flag");
    }

    @Test
    @DisplayName("concurrent stop() calls leave started == false without race conditions")
    void concurrentStopCalls() throws Exception {
        // given: appender is started
        appender.startAppender();
        assertTrue(appender.isStarted());
        // Latch to make both threads start stop() at the same time
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch startSignal = new CountDownLatch(1);
        Runnable stopTask = () -> {
            // signal that this thread is ready
            ready.countDown();
            try {
                // wait for the go‑signal
                startSignal.await();
                // invoke stop()
                appender.stop();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        Thread t1 = new Thread(stopTask, "stop-thread-1");
        Thread t2 = new Thread(stopTask, "stop-thread-2");
        t1.start();
        t2.start();
        // wait until both threads are ready
        assertTrue(ready.await(1, TimeUnit.SECONDS), "Both threads should be ready");
        // release them simultaneously
        startSignal.countDown();
        // wait for both to finish
        t1.join(1000);
        t2.join(1000);
        // then: started flag must be false and no exception should have escaped
        assertFalse(appender.isStarted(), "After concurrent stops, started flag must be false");
    }

    @ParameterizedTest(name = "stop() invoked {0} times should leave started == false")
    @ValueSource(ints = { 1, 2, 3, 5 })
    @DisplayName("stop() idempotence with varying call counts")
    void stopIdempotenceWithMultipleCalls(int callCount) {
        // given: appender started
        appender.startAppender();
        assertTrue(appender.isStarted());
        // when: stop() called 'callCount' times
        for (int i = 0; i < callCount; i++) {
            appender.stop();
        }
        // then: flag stays false
        assertFalse(appender.isStarted(), "After " + callCount + " stop() invocations, started flag must be false");
    }
}
