package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link UnsynchronizedAppenderBase#start()}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Initial state of the {@code started} flag.</li>
 *   <li>State after invoking {@code start()}.</li>
 *   <li>Idempotence of multiple {@code start()} calls.</li>
 *   <li>Thread‑safety / visibility when {@code start()} is called concurrently.</li>
 *   <li>Preservation of the appender name set before {@code start()}.</li>
 * </ul>
 *
 * <p>No external collaborators are required for these tests, therefore Mockito is not used.
 */
class UnsynchronizedAppenderBase_start_Test {

    /**
     * Minimal concrete implementation of the abstract {@link UnsynchronizedAppenderBase}
     * used solely for lifecycle tests.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: not needed for the start() tests.
        }
    }

    private TestAppender appender;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender if it was started, to keep the lifecycle clean.
        if (appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    /* --------------------------------------------------------------------- */
    /* Existing tests (kept unchanged)                                      */
    /* --------------------------------------------------------------------- */

    @Test
    @DisplayName("start() should set the started flag to true")
    void startSetsStartedFlag() {
        // Given: a freshly created appender (started == false)
        assertFalse(appender.isStarted(), "Appender should not be started before invoking start()");

        // When: start() is called
        appender.start();

        // Then: the started flag must be true
        assertTrue(appender.isStarted(), "Appender should be marked as started after invoking start()");
    }

    @Test
    @DisplayName("start() is idempotent – multiple invocations keep started flag true")
    void startIsIdempotent() {
        // Given: the appender is not started yet
        assertFalse(appender.isStarted());

        // When: start() is called twice
        appender.start();
        appender.start(); // second call should not change the state

        // Then: the started flag remains true
        assertTrue(appender.isStarted(), "Appender should remain started after multiple start() calls");
    }

    @Test
    @DisplayName("isStarted() reflects the internal started field")
    void isStartedReflectsInternalState() throws NoSuchFieldException, IllegalAccessException {
        // Given: internal field 'started' is false by default
        assertFalse(appender.isStarted());

        // When: we manipulate the internal field via reflection (simulating external change)
        Field startedField = UnsynchronizedAppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true);

        // Then: isStarted() must return true, confirming it delegates to the field
        assertTrue(appender.isStarted(), "isStarted() should reflect the value of the internal 'started' field");
    }

    /* --------------------------------------------------------------------- */
    /* New parameterised test for the StartFlagInitialState group            */
    /* --------------------------------------------------------------------- */

    /**
     * Provides two scenarios:
     * <ul>
     *   <li>Before start() – expect {@code isStarted()} to be {@code false}.</li>
     *   <li>After start() – expect {@code isStarted()} to be {@code true}.</li>
     * </ul>
     */
    private static Stream<StartFlagScenario> startFlagScenarios() {
        return Stream.of(
                new StartFlagScenario(false, false, "isStarted() returns false before start()"),
                new StartFlagScenario(true, true, "isStarted() returns true after start()")
        );
    }

    private static class StartFlagScenario {
        final boolean invokeStart;
        final boolean expectedStarted;
        final String description;

        StartFlagScenario(boolean invokeStart, boolean expectedStarted, String description) {
            this.invokeStart = invokeStart;
            this.expectedStarted = expectedStarted;
            this.description = description;
        }

        @Override public String toString() {
            return description;
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("startFlagScenarios")
    @DisplayName("StartFlagInitialState – verify started flag before and after start()")
    void startFlagInitialState(StartFlagScenario scenario) {
        // Given: a fresh appender (started == false)
        assertFalse(appender.isStarted(), "Pre‑condition: appender must not be started");

        // When: optionally invoke start()
        if (scenario.invokeStart) {
            appender.start();
        }

        // Then: the flag reflects the expected state
        assertEquals(scenario.expectedStarted, appender.isStarted(),
                "Unexpected started flag state for scenario: " + scenario.description);
    }

    /* --------------------------------------------------------------------- */
    /* Test for the StartThreadSafety group                                   */
    /* --------------------------------------------------------------------- */

    @Test
    @DisplayName("Concurrent start() invocations leave the appender started")
    void startThreadSafety() throws InterruptedException {
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        // Each thread will wait on startLatch, then call start()
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                readyLatch.countDown(); // signal readiness
                try {
                    startLatch.await(); // wait for the go‑signal
                    appender.start();   // concurrent start()
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown(); // signal completion
                }
            });
        }

        // Ensure all threads are ready before releasing them simultaneously
        readyLatch.await();
        startLatch.countDown(); // fire all threads
        doneLatch.await();      // wait for all to finish
        executor.shutdownNow();

        // The volatile 'started' flag must be true after all concurrent calls
        assertTrue(appender.isStarted(),
                "After concurrent start() calls the appender should be marked as started");
    }

    /* --------------------------------------------------------------------- */
    /* Test for the StartPreservesName group                                  */
    /* --------------------------------------------------------------------- */

    @Test
    @DisplayName("setName() before start() is preserved after start()")
    void startPreservesName() {
        // Given: a name is set prior to start()
        String expectedName = "MyTestAppender";
        appender.setName(expectedName);
        assertEquals(expectedName, appender.getName(),
                "Pre‑condition: getName() should return the name that was set");

        // When: start() is invoked
        appender.start();

        // Then: the name must remain unchanged
        assertEquals(expectedName, appender.getName(),
                "The appender name should not be altered by start()");
    }
}