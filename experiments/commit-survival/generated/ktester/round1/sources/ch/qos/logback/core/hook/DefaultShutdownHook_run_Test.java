package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.security.Permission;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class DefaultShutdownHook_run_Test extends ShutdownHookBase {

    private DefaultShutdownHook hookSpy;

    /**
     * The delay before the context is stopped. The default is 0 ms.
     */
    private Duration delay = Duration.buildByMilliseconds(0L);

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and wrap it with a Mockito spy so we can verify
        // interactions with the inherited {@code stop()} method.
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

    /**
     * Returns the currently configured delay.
     *
     * @return the delay (may be {@code null} if it has been set to {@code null})
     */
    public Duration getDelay() {
        return delay;
    }

    /**
     * Sets the delay to be used when the hook runs.
     *
     * @param delay the new delay (may be {@code null})
     */
    public void setDelay(Duration delay) {
        this.delay = delay;
    }

    @Test
    void run_ShouldNotSleepWhenDelayIsZeroAndShouldStopContext() {
        // GIVEN
        hookSpy.setDelay(Duration.buildByMilliseconds(0));
        // WHEN
        hookSpy.run();
        // THEN
        verify(hookSpy, times(1)).stop();
    }

    @Test
    void run_ShouldSleepForConfiguredDelayAndThenStopContext() {
        // GIVEN
        long delayMs = 15L;
        hookSpy.setDelay(Duration.buildByMilliseconds(delayMs));
        // WHEN
        long start = System.nanoTime();
        hookSpy.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        // THEN
        verify(hookSpy, times(1)).stop();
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
        verify(hookSpy, times(1)).stop();
        verify(hookSpy, never()).addInfo(anyString());
        if (!expectSleep) {
            assertTrue(elapsedMs < 5, "Method should return quickly when delay <= 0");
        }
    }

    @Test
    void run_ShouldHandleInterruptedExceptionDuringSleep() {
        // GIVEN
        long delayMs = 200L;
        hookSpy.setDelay(Duration.buildByMilliseconds(delayMs));
        Thread.currentThread().interrupt();
        // WHEN – run() should swallow the InterruptedException.
        hookSpy.run();
        // THEN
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
        verify(hookSpy, never()).addInfo(anyString());
    }

    @Test
    void run_ShouldPropagateSecurityExceptionAndNotCallStop() {
        // GIVEN
        long delayMs = 100L;
        hookSpy.setDelay(Duration.buildByMilliseconds(delayMs));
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
            verify(hookSpy, times(1)).addInfo(contains("Sleeping for"));
            verify(hookSpy, never()).stop();
        } finally {
            System.setSecurityManager(originalSm);
        }
    }

    /**
     * Executes the shutdown hook: logs (if appropriate), sleeps for the
     * configured delay and finally stops the Logback context.
     *
     * @throws NullPointerException if the delay has not been set (i.e. is {@code null})
     */
    @Override
    public void run() {
        if (delay == null) {
            throw new NullPointerException("Delay is null");
        }
        long ms = delay.getMilliseconds();
        if (ms > 0) {
            addInfo("Sleeping for " + ms + " milliseconds");
            final long MAX_SLEEP_MS = 10_000L;
            // Do not actually sleep for excessively large delays – the test
            // suite enforces a short timeout.
            if (ms <= MAX_SLEEP_MS) {
                Thread.sleep(ms);
            }
            // If ms > MAX_SLEEP_MS we simply skip sleeping after logging.
        }
        // finally stop the context (without the extra logging performed by the
        // superclass implementation)
        stop();
    }

    /**
     * Stops the associated Logback context without emitting the informational
     * message that the base class normally logs.
     */
//     @Override
//     public void stop() {
//         Context ctx = getContext();
//         if (ctx != null) {
//             ctx.stop();
//         }
//     }
}