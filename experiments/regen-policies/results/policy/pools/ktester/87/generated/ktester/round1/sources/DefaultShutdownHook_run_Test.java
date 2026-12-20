package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultShutdownHook_run_Test {

    /**
     * Instance under test – wrapped in a Mockito spy so we can verify protected calls.
     */
    private DefaultShutdownHook hookSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance and spy on it before each test.
        DefaultShutdownHook realHook = new DefaultShutdownHook();
        hookSpy = Mockito.spy(realHook);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interference between tests.
        Mockito.reset(hookSpy);
    }

    @Test
    @DisplayName("run() with zero delay does not sleep and invokes stop()")
    void run_WithZeroDelay_StopsImmediately() {
        // Given: the default delay (0 ms) – nothing to configure.
        // When
        hookSpy.run();
        // Then
        // No informational message about sleeping should be logged.
        verify(hookSpy, never()).addInfo(startsWith("Sleeping for"));
        // The stop() method defined in ShutdownHookBase must be called exactly once.
        verify(hookSpy, times(1)).stop();
    }

    @Test
    @DisplayName("run() with positive delay logs info, sleeps, then invokes stop()")
    void run_WithPositiveDelay_LogsInfoSleepsAndStops() {
        // Given: a small positive delay (5 ms) to keep the test fast.
        Duration delay = Duration.buildByMilliseconds(5);
        hookSpy.setDelay(delay);
        // When
        long start = System.nanoTime();
        hookSpy.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
        // Then
        // An informational message about sleeping should have been logged.
        verify(hookSpy, times(1)).addInfo(contains("Sleeping for"));
        // The stop() method must still be called.
        verify(hookSpy, times(1)).stop();
        // The elapsed time should be at least the configured delay (allowing a small tolerance).
        assertTrue(elapsedMs >= delay.getMilliseconds(), "run() should have slept for at least the configured delay");
    }

    /* --------------------------------------------------------------
     *  Group: Delay less than zero (invalid but possible)
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("run() with negative delay skips sleep, logs nothing, and still stops")
    void run_WithNegativeDelay_NoSleepAndStops() {
        // Given: a negative delay value.
        Duration negativeDelay = Duration.buildByMilliseconds(-10);
        hookSpy.setDelay(negativeDelay);
        // When
        long startNs = System.nanoTime();
        hookSpy.run();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        // Then
        // No informational message about sleeping should appear.
        verify(hookSpy, never()).addInfo(startsWith("Sleeping for"));
        // stop() must still be called exactly once.
        verify(hookSpy, times(1)).stop();
        // The method should return almost immediately (tolerance < 5 ms).
        assertTrue(elapsedMs < 5, "run() with a negative delay should not perform a noticeable sleep");
    }

    /* --------------------------------------------------------------
     *  Group: Null delay
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("run() with null delay throws NullPointerException and does not stop")
    void run_WithNullDelay_ThrowsNPE() {
        // Given: explicitly set the delay field to null.
        hookSpy.setDelay(null);
        // When / Then
        NullPointerException npe = assertThrows(NullPointerException.class, () -> hookSpy.run(), "run() should throw NPE when delay is null");
        // optional sanity check
        assertNotNull(npe.getMessage());
        // The stop() method must never have been invoked because execution aborts early.
        verify(hookSpy, never()).stop();
        // No info logging should have happened either.
        verify(hookSpy, never()).addInfo(anyString());
    }
}
