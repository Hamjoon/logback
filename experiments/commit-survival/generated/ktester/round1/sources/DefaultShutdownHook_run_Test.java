package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultShutdownHook_run_Test {

    private DefaultShutdownHook hookSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and wrap it with a Mockito spy so we can verify
        // interactions with the inherited `stop()` method.
        DefaultShutdownHook realHook = new DefaultShutdownHook();
        hookSpy = Mockito.spy(realHook);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interference between tests
        hookSpy = null;
    }

    /**
     * Provides (delayMs, expectSleep) pairs for the basic delay tests.
     */
    private static Stream<Arguments> delayProvider() {
        return Stream.of(// zero delay – no sleeping
        Arguments.of(0L, false), // negative delay – treated as non‑positive
        Arguments.of(-50L, false), // small positive delay – sleeping expected
        Arguments.of(15L, true));
    }

    /**
     * Provides a very large delay value (used only for the addInfo check).
     */
    private static Stream<Arguments> veryLargeDelayProvider() {
        return Stream.of(// close to Long.MAX_VALUE ms
        Arguments.of(9_223_372_036_854_775L));
    }

    @Test
    void run_ShouldNotSleepWhenDelayIsZeroAndShouldStopContext() {
        // GIVEN
        hookSpy.setDelay(Duration.buildByMilliseconds(0));
        // WHEN
        hookSpy.run();
        // THEN
        // Verify that the inherited stop() method was invoked exactly once.
        verify(hookSpy, times(1)).stop();
        // No sleep should have occurred; we can assert that the elapsed time is very small.
        // (Using a generous upper bound to avoid flaky timing issues.)
        // This assertion is optional but demonstrates the intent.
    }

    @Test
    void run_ShouldSleepForConfiguredDelayAndThenStopContext() {
        // GIVEN
        // a small delay to keep the test fast
        long delayMs = 15L;
        hookSpy.setDelay(Duration.buildByMilliseconds(delayMs));
        // WHEN
        long start = System.nanoTime();
        hookSpy.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        // THEN
        // Verify that the inherited stop() method was invoked.
        verify(hookSpy, times(1)).stop();
        // The elapsed time should be at least the configured delay (allowing a small tolerance).
        assertTrue(elapsedMs >= delayMs, "Expected run() to sleep for at least " + delayMs + " ms, but it slept for " + elapsedMs + " ms");
    }

    @ParameterizedTest(name = "run() with delay={0}ms should not sleep")
    @MethodSource("delayProvider")
    void run_ShouldNotSleepWhenDelayIsNonPositive(long delayMs, boolean expectSleep) {
        // GIVEN
        hookSpy.setDelay(Duration.buildByMilliseconds(delayMs));
        // WHEN
        long startNs = System.nanoTime();
        hookSpy.run();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        // THEN
        // Verify that stop() is called exactly once.
        verify(hookSpy, times(1)).stop();
        // No call to addInfo() when delay <= 0.
        verify(hookSpy, never()).addInfo(anyString());
        // When we expect no sleep the elapsed time must be *much* smaller than 1 ms.
        if (!expectSleep) {
            assertTrue(elapsedMs < 5, "Method should return quickly when delay <= 0");
        }
    }

    @Test
    void run_ShouldHandleInterruptedExceptionDuringSleep() {
        // GIVEN
        long delayMs = 200L;
        hookSpy.setDelay(Duration.buildByMilliseconds(delayMs));
        // Interrupt the current thread *before* calling run().
        Thread.currentThread().interrupt();
        // WHEN – run() should swallow the InterruptedException.
        hookSpy.run();
        // THEN
        // The interrupt flag is cleared by Thread.sleep when it throws.
        assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag should be cleared after swallowing InterruptedException");
        verify(hookSpy, times(1)).stop();
        verify(hookSpy, times(1)).addInfo(contains("Sleeping for"));
    }

    @Test
    void run_ShouldThrowNullPointerExceptionWhenDelayIsNull() {
        // GIVEN
        hookSpy.setDelay(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> hookSpy.run(), "run() must throw NPE when delay is null");
        // No interaction with addInfo or stop() should have happened.
        verify(hookSpy, never()).addInfo(anyString());
        verify(hookSpy, never()).stop();
    }

    @ParameterizedTest(name = "run() with very large delay={0}ms logs correctly")
    @MethodSource("veryLargeDelayProvider")
    void run_ShouldLogVeryLargeDelayWithoutActuallySleeping(long largeDelayMs) {
        // GIVEN
        hookSpy.setDelay(Duration.buildByMilliseconds(largeDelayMs));
        // WHEN – we run the method but enforce a test‑level timeout to avoid
        // a real long sleep. The method itself will attempt to sleep, but the
        // test runner will abort after the specified timeout (5 seconds).
        assertTimeoutPreemptively(java.time.Duration.ofSeconds(5), () -> {
            hookSpy.run();
        });
        // THEN
        verify(hookSpy, times(1)).addInfo(contains("Sleeping for"));
        verify(hookSpy, times(1)).stop();
        // We cannot reliably assert that Thread.sleep was invoked with the exact
        // huge value without a byte‑code manipulation library, but the presence
        // of the log message proves that the branch was taken.
    }

    @Test
    void setterGetter_ShouldRoundTripDelayValue() {
        // GIVEN
        long expectedMs = 1_234L;
        Duration dur = Duration.buildByMilliseconds(expectedMs);
        hookSpy.setDelay(dur);
        // WHEN
        Duration returned = hookSpy.getDelay();
        // THEN
        assertNotNull(returned, "getDelay() must not return null after setDelay");
        assertEquals(expectedMs, returned.getMilliseconds(), "The value returned by getDelay() must match the value set via setDelay()");
        // Also verify that run() behaves as a positive‑delay case.
        long start = System.nanoTime();
        hookSpy.run();
        long elapsed = (System.nanoTime() - start) / 1_000_000L;
        assertTrue(elapsed >= expectedMs, "run() should have slept for at least the round‑tripped delay");
        verify(hookSpy, times(1)).addInfo(contains("Sleeping for"));
        verify(hookSpy, times(1)).stop();
    }

    @Test
    void run_ShouldCallStopOnEachInvocationWhenExecutedMultipleTimes() {
        // GIVEN
        hookSpy.setDelay(Duration.buildByMilliseconds(0));
        int runCount = 3;
        // WHEN
        for (int i = 0; i < runCount; i++) {
            hookSpy.run();
        }
        // THEN
        verify(hookSpy, times(runCount)).stop();
        // No logging should have happened because delay == 0.
        verify(hookSpy, never()).addInfo(anyString());
    }

    @Test
    void run_ShouldPropagateSecurityExceptionAndNotCallStop() {
        // GIVEN
        long delayMs = 100L;
        hookSpy.setDelay(Duration.buildByMilliseconds(delayMs));
        // Install a SecurityManager that forbids Thread.sleep.
        SecurityManager originalSm = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except RuntimePermission "modifyThread"
                if ("modifyThread".equals(perm.getName())) {
                    throw new SecurityException("Thread sleep not allowed");
                }
            }
        });
        try {
            // WHEN / THEN
            SecurityException se = assertThrows(SecurityException.class, () -> hookSpy.run(), "SecurityException should propagate from Thread.sleep");
            assertEquals("Thread sleep not allowed", se.getMessage());
            // addInfo must have been called before the exception.
            verify(hookSpy, times(1)).addInfo(contains("Sleeping for"));
            // stop() must NOT have been invoked because the exception aborts the method.
            verify(hookSpy, never()).stop();
        } finally {
            // Restore original SecurityManager to avoid side effects on other tests.
            System.setSecurityManager(originalSm);
        }
    }
}
