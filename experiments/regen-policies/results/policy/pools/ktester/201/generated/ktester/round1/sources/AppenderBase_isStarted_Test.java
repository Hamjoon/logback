package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import java.util.concurrent.atomic.AtomicReference;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderBase_isStarted_Test {

    private TestAppender appender;

    /**
     * Simple concrete appender used only for testing the {@code isStarted} contract.
     */
    private static class TestAppender extends AppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test appender does not actually output anything.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case a test forgets to do so.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    private static Stream<Arguments> lifecycleSequencesProvider() {
        return Stream.of(// start → stop → start  => true
        Arguments.of(List.of("start", "stop", "start"), true, "A sequence start‑stop‑start should leave the appender started"), // stop → stop            => false
        Arguments.of(List.of("stop", "stop"), false, "Repeated stops must keep the appender stopped"), // start → start → start => true (idempotent start)
        Arguments.of(List.of("start", "start", "start"), true, "Multiple starts must keep the appender started"), // stop → stop → stop   => false (idempotent stop)
        Arguments.of(List.of("stop", "stop", "stop"), false, "Multiple stops must keep the appender stopped"), // start → stop → stop   => false
        Arguments.of(List.of("start", "stop", "stop"), false, "Extra stop after a stop must not flip the flag back to true"), // stop → start → stop   => false
        Arguments.of(List.of("stop", "start", "stop"), false, "Stopping after a start must end in stopped state"));
    }

    /**
     * Helper that forces the protected {@code started} field to a given value via reflection.
     */
    private void setStartedViaReflection(boolean value) throws Exception {
        Field f = AppenderBase.class.getDeclaredField("started");
        f.setAccessible(true);
        f.setBoolean(appender, value);
    }

    private static Stream<Arguments> reflectionInteractionProvider() {
        return Stream.of(// start → reflection false → start => true
        Arguments.of("start", false, "start", true, "Start, force false, start again → true"), // stop → reflection true → stop => false
        Arguments.of("stop", true, "stop", false, "Stop, force true, stop again → false"), // start → reflection true (no further action) => true
        Arguments.of("start", true, null, true, "Start then force true → still true"));
    }

    private static Stream<Arguments> repeatIsStartedProvider() {
        return Stream.of(Arguments.of("start", 5, true, "Repeated isStarted() after start should stay true"), Arguments.of("stop", 3, false, "Repeated isStarted() after stop should stay false"));
    }

    @Test
    @DisplayName("isStarted() returns false for a newly created appender")
    void shouldReturnFalseWhenNeverStarted() {
        // GIVEN – a freshly constructed appender (setup in @BeforeEach)
        // WHEN
        boolean started = appender.isStarted();
        // THEN
        assertFalse(started, "Appender should not be started immediately after construction");
    }

    @Test
    @DisplayName("isStarted() returns true after start() is called")
    void shouldReturnTrueAfterStart() {
        // GIVEN – a freshly constructed appender
        // WHEN
        appender.start();
        boolean started = appender.isStarted();
        // THEN
        assertTrue(started, "Appender should report started after invoking start()");
    }

    @Test
    @DisplayName("isStarted() returns false after stop() is called")
    void shouldReturnFalseAfterStop() {
        // GIVEN – an appender that has been started
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started before stopping");
        // WHEN
        appender.stop();
        boolean started = appender.isStarted();
        // THEN
        assertFalse(started, "Appender should not be started after invoking stop()");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("lifecycleSequencesProvider")
    void shouldRespectLifecycleSequences(List<String> actions, boolean expected, String description) {
        // GIVEN
        for (String act : actions) {
            if ("start".equals(act)) {
                appender.start();
            } else if ("stop".equals(act)) {
                appender.stop();
            }
        }
        // WHEN
        boolean actual = appender.isStarted();
        // THEN
        assertEquals(expected, actual, description);
    }

    @Test
    @DisplayName("Reflection can set started = true")
    void reflectionSetStartedTrue() throws Exception {
        // GIVEN
        setStartedViaReflection(true);
        // WHEN
        boolean actual = appender.isStarted();
        // THEN
        assertTrue(actual, "isStarted() must reflect the value set via reflection");
    }

    @Test
    @DisplayName("Reflection can set started = false")
    void reflectionSetStartedFalse() throws Exception {
        // GIVEN
        setStartedViaReflection(false);
        // WHEN
        boolean actual = appender.isStarted();
        // THEN
        assertFalse(actual, "isStarted() must reflect the value set via reflection");
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("reflectionInteractionProvider")
    void reflectionInteraction(String initialAction, boolean reflectionValue, String postReflectionAction, boolean expected, String description) throws Exception {
        // GIVEN – optional initial lifecycle action
        if ("start".equals(initialAction)) {
            appender.start();
        } else if ("stop".equals(initialAction)) {
            appender.stop();
        }
        // WHEN – force the flag via reflection
        setStartedViaReflection(reflectionValue);
        // OPTIONAL post‑reflection lifecycle call
        if (postReflectionAction != null) {
            if ("start".equals(postReflectionAction)) {
                appender.start();
            } else if ("stop".equals(postReflectionAction)) {
                appender.stop();
            }
        }
        // THEN
        assertEquals(expected, appender.isStarted(), description);
    }

    @Test
    @DisplayName("Concurrent start() calls leave the appender started")
    void concurrentStartOnly() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal that this thread is ready
                ready.countDown();
                try {
                    // wait for the go‑signal
                    startSignal.await();
                    // invoke start()
                    appender.start();
                } catch (InterruptedException ignored) {
                } finally {
                    done.countDown();
                }
            });
        }
        // Wait until all threads are ready, then fire the start signal
        ready.await();
        startSignal.countDown();
        // wait for all threads to finish
        done.await();
        executor.shutdownNow();
        assertTrue(appender.isStarted(), "After many concurrent start() calls the appender must be started");
    }

    @Test
    @DisplayName("Concurrent stop() calls leave the appender stopped")
    void concurrentStopOnly() throws Exception {
        // Ensure the appender is started before we issue concurrent stops
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        int threadCount = 8;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                ready.countDown();
                try {
                    startSignal.await();
                    appender.stop();
                } catch (InterruptedException ignored) {
                } finally {
                    done.countDown();
                }
            });
        }
        ready.await();
        startSignal.countDown();
        done.await();
        executor.shutdownNow();
        assertFalse(appender.isStarted(), "After many concurrent stop() calls the appender must be stopped");
    }

    @Test
    @DisplayName("Mixed concurrent start/stop reflects the last operation")
    void concurrentMixedStartStop() throws Exception {
        // We'll launch a mixture of start and stop calls.
        // The last thread to finish will record its action in a shared variable.
        final List<String> actions = List.of("start", "stop", "start", "stop", "start");
        final AtomicReference<String> lastAction = new AtomicReference<>();
        ExecutorService executor = Executors.newFixedThreadPool(actions.size());
        CountDownLatch ready = new CountDownLatch(actions.size());
        CountDownLatch go = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(actions.size());
        for (String act : actions) {
            executor.submit(() -> {
                ready.countDown();
                try {
                    go.await();
                    if ("start".equals(act)) {
                        appender.start();
                    } else {
                        appender.stop();
                    }
                    // record the action that just happened
                    lastAction.set(act);
                } catch (InterruptedException ignored) {
                } finally {
                    done.countDown();
                }
            });
        }
        // all threads ready
        ready.await();
        // let them run
        go.countDown();
        // wait for completion
        done.await();
        executor.shutdownNow();
        boolean expected = "start".equals(lastAction.get());
        assertEquals(expected, appender.isStarted(), "isStarted() should reflect the last lifecycle operation performed concurrently");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("repeatIsStartedProvider")
    void repeatedIsStartedCalls(String action, int repeatCalls, boolean expected, String description) {
        // GIVEN
        if ("start".equals(action)) {
            appender.start();
        } else {
            appender.stop();
        }
        // WHEN & THEN – call isStarted() repeatedly and assert each time
        for (int i = 0; i < repeatCalls; i++) {
            assertEquals(expected, appender.isStarted(), description + " (iteration " + (i + 1) + ")");
        }
    }

    @Test
    @DisplayName("Reflection after normal start does not affect subsequent start")
    void reflectionAfterStartThenStartAgain() throws Exception {
        // start normally
        appender.start();
        assertTrue(appender.isStarted());
        // force false via reflection
        setStartedViaReflection(false);
        assertFalse(appender.isStarted());
        // start again – should bring flag back to true
        appender.start();
        assertTrue(appender.isStarted(), "Calling start() after reflection‑forced false must set started to true");
    }

    @Test
    @DisplayName("Reflection after normal stop does not affect subsequent stop")
    void reflectionAfterStopThenStopAgain() throws Exception {
        // ensure stopped state first
        appender.stop();
        assertFalse(appender.isStarted());
        // force true via reflection
        setStartedViaReflection(true);
        assertTrue(appender.isStarted());
        // stop again – should clear the flag
        appender.stop();
        assertFalse(appender.isStarted(), "Calling stop() after reflection‑forced true must set started to false");
    }
}