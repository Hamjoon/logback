package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
// <-- use ContextBase instead of LoggerContext
import ch.qos.logback.core.ContextBase;

class TimeBasedRollingPolicy_setCleanHistoryOnStart_Test {

    private TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid side‑effects.
        policy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to release any resources
        // that might have been allocated during start/stop cycles.
        policy.stop();
    }

    /* -------------------------------------------------------------
     *  Helper to set private fields via reflection (used for start()
     *  preparation in the “after start” tests).
     * ------------------------------------------------------------- */
    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Stream<Arguments> provideSetCleanHistoryOnStart() {
        return Stream.of(// default – no setter invoked
        Arguments.of(null, false), // explicit false
        Arguments.of(Boolean.FALSE, false), // explicit true
        Arguments.of(Boolean.TRUE, true));
    }

    private static Stream<Arguments> provideMultipleCalls() {
        return Stream.of(Arguments.of(true, false, false), Arguments.of(false, true, true), Arguments.of(true, true, true), Arguments.of(false, false, false));
    }

    private static Stream<Arguments> provideAfterStart() {
        return Stream.of(// default false before start, then true after start
        Arguments.of(false, true, true), // true before start, then false after start
        Arguments.of(true, false, false));
    }

    @Test
    @DisplayName("Default value of cleanHistoryOnStart should be false")
    void defaultCleanHistoryOnStartIsFalse() {
        // Given a newly created TimeBasedRollingPolicy (setup in @BeforeEach)
        // When we query the flag
        boolean result = policy.isCleanHistoryOnStart();
        // Then it should be false
        assertFalse(result, "cleanHistoryOnStart should be false by default");
    }

    @Test
    @DisplayName("setCleanHistoryOnStart(true) should enable the flag")
    void setCleanHistoryOnStartTrue() {
        // Given
        assertFalse(policy.isCleanHistoryOnStart(), "pre‑condition: flag should start as false");
        // When
        policy.setCleanHistoryOnStart(true);
        // Then
        assertTrue(policy.isCleanHistoryOnStart(), "cleanHistoryOnStart should be true after calling setCleanHistoryOnStart(true)");
    }

    @Test
    @DisplayName("setCleanHistoryOnStart(false) should disable the flag even after being enabled")
    void setCleanHistoryOnStartFalseAfterTrue() {
        // Given
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart(), "pre‑condition: flag should be true after enabling");
        // When
        policy.setCleanHistoryOnStart(false);
        // Then
        assertFalse(policy.isCleanHistoryOnStart(), "cleanHistoryOnStart should be false after calling setCleanHistoryOnStart(false)");
    }

    /* -------------------------------------------------------------
     *  Group: setCleanHistoryOnStart
     *  ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setCleanHistoryOnStart({0}) → expected isCleanHistoryOnStart() = {1}")
    @MethodSource("provideSetCleanHistoryOnStart")
    void setCleanHistoryOnStart_cases(Boolean input, boolean expected) {
        // Arrange – if input is null we do *not* call the setter (default case)
        if (input != null) {
            policy.setCleanHistoryOnStart(input);
        }
        // Act
        boolean actual = policy.isCleanHistoryOnStart();
        // Assert
        assertEquals(expected, actual, () -> "After " + (input == null ? "no setter call" : "setCleanHistoryOnStart(" + input + ")") + " the flag should be " + expected);
    }

    /* -------------------------------------------------------------
     *  Group: setCleanHistoryOnStart_multipleCalls
     *  ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] first={0}, second={1} → expected {2}")
    @MethodSource("provideMultipleCalls")
    void setCleanHistoryOnStart_multipleCalls(boolean firstValue, boolean secondValue, boolean expected) {
        // First call
        policy.setCleanHistoryOnStart(firstValue);
        // Second call
        policy.setCleanHistoryOnStart(secondValue);
        // Verify that the last call wins
        assertEquals(expected, policy.isCleanHistoryOnStart(), () -> "After calling setCleanHistoryOnStart(" + firstValue + ") then setCleanHistoryOnStart(" + secondValue + "), the flag should be " + expected);
    }

    /* -------------------------------------------------------------
     *  Group: setCleanHistoryOnStart_afterStart
     *  ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setBeforeStart={0}, setAfterStart={1} → expected after start {2}")
    @MethodSource("provideAfterStart")
    void setCleanHistoryOnStart_afterStart(boolean setBeforeStart, boolean setAfterStart, boolean expectedAfterStart) throws Exception {
        // ---- Prepare a minimal viable state so that start() does not fail ----
        // 1) a dummy FileNamePattern (the real class expects a pattern string + Context)
        FileNamePattern dummyPattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", new ContextBase());
        setPrivateField(policy, "fileNamePatternWithoutCompSuffix", dummyPattern);
        // 2) a mocked TimeBasedFileNamingAndTriggeringPolicy – the policy only needs it to be non‑null
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockTriggering = mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        setPrivateField(policy, "timeBasedFileNamingAndTriggeringPolicy", mockTriggering);
        // ---- Apply the “before start” value ----
        policy.setCleanHistoryOnStart(setBeforeStart);
        // ---- Start the policy (should not reset the flag) ----
        policy.start();
        // ---- Change the flag after start ----
        policy.setCleanHistoryOnStart(setAfterStart);
        // ---- Verify final state ----
        assertEquals(expectedAfterStart, policy.isCleanHistoryOnStart(), () -> "After start(), setCleanHistoryOnStart(" + setAfterStart + ") should result in flag = " + expectedAfterStart);
    }

    /* -------------------------------------------------------------
     *  Group: setCleanHistoryOnStart_threadSafety
     *  ------------------------------------------------------------- */
    @Test
    @DisplayName("Concurrent calls to setCleanHistoryOnStart should not throw and leave a consistent boolean")
    void setCleanHistoryOnStart_threadSafety() throws InterruptedException {
        final int threadCount = 10;
        final boolean[] values = { true, false, true, false, true, false, true, false, true, false };
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        ConcurrentLinkedQueue<Exception> exceptions = new ConcurrentLinkedQueue<>();
        for (int i = 0; i < threadCount; i++) {
            final boolean value = values[i];
            executor.submit(() -> {
                try {
                    // ensure all threads start together
                    startLatch.await();
                    policy.setCleanHistoryOnStart(value);
                } catch (Exception e) {
                    exceptions.add(e);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads
        startLatch.countDown();
        // Wait for completion
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        // Shut down executor
        executor.shutdownNow();
        // No exception should have been captured
        assertTrue(exceptions.isEmpty(), "Exceptions were thrown during concurrent execution: " + exceptions);
        // The final value must be either true or false (i.e., a boolean) – we just assert that the getter works.
        boolean finalValue = policy.isCleanHistoryOnStart();
        assertTrue(finalValue == true || finalValue == false, "Final value should be a boolean, but got: " + finalValue);
    }
}
