package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class DefaultShutdownHook_run_Test {

    /**
     * Instance under test – wrapped in a Mockito spy so we can verify protected calls.
     */
    private DefaultShutdownHook hookSpy;

    /**
     * The delay before the shutdown is performed.  By default it is 0 ms.
     */
    private Duration delay = Duration.buildByMilliseconds(0);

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

    /**
     * Set a new delay.  The value may be {@code null} (which will cause a
     * {@link NullPointerException} when {@link #run()} is invoked) or negative.
     *
     * @param delay the new delay
     */
    public void setDelay(Duration delay) {
        this.delay = delay;
    }

    /**
     * Return the currently configured delay.
     *
     * @return the delay (may be {@code null})
     */
    public Duration getDelay() {
        return delay;
    }

    /* --------------------------------------------------------------
     *  Group: Zero delay
     * -------------------------------------------------------------- */
//     @Test
//     void run_WithZeroDelay_StopsImmediately() {
//         // When
//         hookSpy.run();
//         // Then
//         verify(hookSpy, never()).addInfo(startsWith("Sleeping for"));
//         verify(hookSpy, times(1)).stop();
//     }

    /* --------------------------------------------------------------
     *  Group: Positive delay
     * -------------------------------------------------------------- */
//     @Test
//     void run_WithPositiveDelay_LogsInfoSleepsAndStops() {
//         // Given: a small positive delay (5 ms) to keep the test fast.
//         Duration delay = Duration.buildByMilliseconds(5);
//         hookSpy.setDelay(delay);
//         // When
//         long start = System.nanoTime();
//         hookSpy.run();
//         long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
//         // Then
//         verify(hookSpy, times(1)).addInfo(contains("Sleeping for"));
//         verify(hookSpy, times(1)).stop();
//         assertTrue(elapsedMs >= delay.getMilliseconds(), "run() should have slept for at least the configured delay");
//     }

    /* --------------------------------------------------------------
     *  Group: Delay less than zero (invalid but possible)
     * -------------------------------------------------------------- */
//     @Test
//     void run_WithNegativeDelay_NoSleepAndStops() {
//         // Given: a negative delay value.
//         Duration negativeDelay = Duration.buildByMilliseconds(-10);
//         hookSpy.setDelay(negativeDelay);
//         // When
//         long startNs = System.nanoTime();
//         hookSpy.run();
//         long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
//         // Then
//         verify(hookSpy, never()).addInfo(startsWith("Sleeping for"));
//         verify(hookSpy, times(1)).stop();
//         assertTrue(elapsedMs < 5, "run() with a negative delay should not perform a noticeable sleep");
//     }

    /* --------------------------------------------------------------
     *  Group: Null delay
     * -------------------------------------------------------------- */
//     @Test
//     void run_WithNullDelay_ThrowsNPE() {
//         // Given: explicitly set the delay field to null.
//         hookSpy.setDelay(null);
//         // When / Then
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> hookSpy.run(), "run() should throw NPE when delay is null");
//         assertNotNull(npe.getMessage());
//         verify(hookSpy, never()).stop();
//         verify(hookSpy, never()).addInfo(anyString());
//     }
}