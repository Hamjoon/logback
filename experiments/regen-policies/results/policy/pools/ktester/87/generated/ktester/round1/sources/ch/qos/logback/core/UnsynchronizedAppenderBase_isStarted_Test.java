package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import static org.mockito.ArgumentMatchers.any;

@TestInstance(Lifecycle.PER_CLASS)
class UnsynchronizedAppenderBase_isStarted_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation of the abstract class for testing purposes.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we only need the start/stop lifecycle for the tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case a test left it started.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

//     private static Stream<Executable> startStopCycleProvider() {
//         return Stream.of(// start → true
//         () -> {
//             appender.start();
//             assertTrue(appender.isStarted(), "After start() the flag must be true");
//         }, // stop → false
//         () -> {
//             appender.stop();
//             assertFalse(appender.isStarted(), "After stop() the flag must be false");
//         }, // start again → true
//         () -> {
//             appender.start();
//             assertTrue(appender.isStarted(), "After second start() the flag must be true again");
//         });
//     }

    @Test
    void isStarted_returnsFalseByDefault() {
        // GIVEN a freshly created appender (setup in @BeforeEach)
        // WHEN we query its started state
        boolean result = appender.isStarted();
        // THEN it should be false
        assertFalse(result, "Appender should not be started immediately after construction");
    }

    @Test
    void isStarted_returnsTrueAfterStart() {
        // GIVEN an appender that has not been started yet
        assertFalse(appender.isStarted(), "Pre‑condition: appender must be stopped");
        // WHEN we start it
        appender.start();
        // THEN isStarted should report true
        assertTrue(appender.isStarted(), "Appender should report started after start() is invoked");
    }

    @Test
    void isStarted_returnsFalseAfterStop() {
        // GIVEN an appender that has been started
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        // WHEN we stop it
        appender.stop();
        // THEN isStarted should report false
        assertFalse(appender.isStarted(), "Appender should report not started after stop() is invoked");
    }

    @Test
    void isStarted_isIdempotentWhenStartCalledMultipleTimes() {
        // GIVEN an appender that is started once
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        // WHEN start() is called again
        appender.start();
        // THEN the state should remain started
        assertTrue(appender.isStarted(), "Repeated start() calls should leave the appender started");
    }

    @Test
    void stop_isIdempotentWhenCalledMultipleTimes() {
        // GIVEN a started appender
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        // WHEN stop() is called the first time
        appender.stop();
        assertFalse(appender.isStarted(), "After first stop() the appender must be stopped");
        // AND stop() is called again
        appender.stop();
        // THEN the state must remain stopped
        assertFalse(appender.isStarted(), "Repeated stop() calls must keep the appender stopped");
    }

    @Test
    void stop_withoutPriorStartLeavesAppenderStopped() {
        // GIVEN a freshly created appender (never started)
        assertFalse(appender.isStarted(), "Pre‑condition: appender must be stopped");
        // WHEN stop() is invoked
        appender.stop();
        // THEN isStarted should still be false
        assertFalse(appender.isStarted(), "Calling stop() without a prior start() must leave the appender stopped");
    }

    @Test
    void multipleStartsWithoutStopKeepsAppenderStarted() {
        // GIVEN a fresh appender
        assertFalse(appender.isStarted(), "Pre‑condition: appender must be stopped");
        // WHEN start() is called three times consecutively
        appender.start();
        appender.start();
        appender.start();
        // THEN the appender must be started
        assertTrue(appender.isStarted(), "Multiple start() calls without stop() must leave the appender started");
    }

    @Test
    void startStopStartCycle_behavesAsExpected() {
        // Cycle 1: start
        appender.start();
        assertTrue(appender.isStarted(), "After first start() the appender must be started");
        // Cycle 1: stop
        appender.stop();
        assertFalse(appender.isStarted(), "After first stop() the appender must be stopped");
        // Cycle 2: start again
        appender.start();
        assertTrue(appender.isStarted(), "After second start() the appender must be started again");
    }

    @Test
    void concurrencyVisibility_startFromBackgroundThread() throws Exception {
        // Use a latch to ensure the background thread has called start() before we read the flag.
        CountDownLatch startLatch = new CountDownLatch(1);
        Thread starter = new Thread(() -> {
            appender.start();
            // signal that start() has completed
            startLatch.countDown();
        });
        starter.start();
        // Wait a reasonable amount of time for the background thread.
        assertTrue(startLatch.await(2, TimeUnit.SECONDS), "Background thread should finish start() quickly");
        // The volatile flag must be visible to this thread.
        assertTrue(appender.isStarted(), "Main thread must see the appender as started after background start()");
    }

//     @Test
//     void lifecycleMethodsUnrelatedToStartFlag_doNotChangeStartedState_beforeStart() {
//         // GIVEN a fresh (not started) appender
//         assertFalse(appender.isStarted(), "Pre‑condition: appender must be stopped");
//         // WHEN we add a filter and clear filters
//         @SuppressWarnings("unchecked")
//         Filter<String> mockFilter = (Filter<String>) mock(Filter.class);
//         when(mockFilter.decide(any())).thenReturn(FilterReply.NEUTRAL);
//         appender.addFilter(mockFilter);
//         appender.clearAllFilters();
//         // THEN the started flag must still be false
//         assertFalse(appender.isStarted(), "addFilter()/clearAllFilters() must not start the appender");
//     }

//     @Test
//     void lifecycleMethodsUnrelatedToStartFlag_doNotChangeStartedState_afterStart() {
//         // GIVEN a started appender
//         appender.start();
//         assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
//         // WHEN we add a filter and clear filters
//         @SuppressWarnings("unchecked")
//         Filter<String> mockFilter = (Filter<String>) mock(Filter.class);
//         when(mockFilter.decide(any())).thenReturn(FilterReply.NEUTRAL);
//         appender.addFilter(mockFilter);
//         appender.clearAllFilters();
//         // THEN the started flag must remain true
//         assertTrue(appender.isStarted(), "addFilter()/clearAllFilters() must not affect the started flag");
//     }

    @Test
    void doAppendDoesNotToggleStartedFlag_whenStarted() {
        // GIVEN a started appender
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        // WHEN we invoke doAppend with a dummy event
        appender.doAppend("dummy-event");
        // THEN the started flag must stay true
        assertTrue(appender.isStarted(), "doAppend() must not change the started flag when appender is started");
    }

    @Test
    void doAppendDoesNotToggleStartedFlag_whenNotStarted() {
        // GIVEN a not‑started appender
        assertFalse(appender.isStarted(), "Pre‑condition: appender must be stopped");
        // WHEN we invoke doAppend with a dummy event
        appender.doAppend("dummy-event");
        // THEN the started flag must stay false
        assertFalse(appender.isStarted(), "doAppend() must not start the appender implicitly");
    }

    @ParameterizedTest
    @MethodSource("startStopCycleProvider")
    void startStopCycles_executeSequentially(Executable step) throws Throwable {
        // Each step is executed in order; the shared appender instance is reused.
        step.execute();
    }
}