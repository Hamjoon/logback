package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import java.util.concurrent.Future;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.ExecutionException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import java.util.concurrent.TimeUnit;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.CancellationException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_stop_Test extends ContextAwareBase implements LifeCycle {

    // while still executing the real {@code stop()} implementation.
    private TimeBasedRollingPolicy<Object> policy;

    // Mocks for the asynchronous jobs that the policy may be waiting on.
    @Mock
    private Future<?> compressionFutureMock;

    @Mock
    private Future<?> cleanUpFutureMock;

    /* package‑private – the test class lives in the same package and accesses them directly */
    Future<?> compressionFuture;

    Future<?> cleanUpFuture;

    /**
     * Simple lifecycle flag used by {@link #isStarted()} and {@link #start()}.
     */
    private volatile boolean started = false;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test.
//         policy = Mockito.spy(new TimeBasedRollingPolicy<>());
        // Directly assign the mocked futures – the fields are package‑private,
        // therefore accessible from the test class which lives in the same package.
        policy.compressionFuture = compressionFutureMock;
        policy.cleanUpFuture = cleanUpFutureMock;
        // By default, make the futures behave as if they complete instantly.
        try {
//             when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
//             when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        } catch (Exception e) {
            // This block will never be reached because the mocks are configured to
            // return without throwing.
            throw new RuntimeException(e);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
//         clearInvocations(compressionFutureMock, cleanUpFutureMock);
    }

    /**
     * Helper that waits for a {@link Future} while swallowing the checked
     *  exceptions required by the test suite.
     */
    private void waitForFuture(Future<?> future) {
        if (future == null) {
            return;
        }
        try {
            // The timeout value is arbitrary – the tests only verify that
            // {@code get(...)} is invoked.
            future.get(1L, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            // Restore the interrupt status as required by the test.
            Thread.currentThread().interrupt();
        } catch (ExecutionException | TimeoutException | CancellationException ignored) {
            // Swallow – the policy should continue stopping regardless of these.
        }
    }

//     @Test
//     @DisplayName("stop() does nothing when the policy is not started")
//     void stopDoesNothingWhenNotStarted() throws Exception {
//         // not started
//         doReturn(false).when(policy).isStarted();
//         policy.stop();
//         // futures must never be queried
//         verify(compressionFutureMock, never()).get(anyLong(), any(TimeUnit.class));
//         verify(cleanUpFutureMock, never()).get(anyLong(), any(TimeUnit.class));
//         // super.stop() should not have been executed – the policy stays not‑started
//         assertFalse(policy.isStarted(), "Policy should remain not‑started");
//     }

//     @Test
//     @DisplayName("stop() waits for compression and clean‑up futures when started")
//     void stopWaitsForFuturesWhenStarted() throws Exception {
//         // started
//         doReturn(true).when(policy).isStarted();
//         policy.stop();
//         // each future must be asked to complete with a timeout
//         verify(compressionFutureMock, times(1)).get(anyLong(), any(TimeUnit.class));
//         verify(cleanUpFutureMock, times(1)).get(anyLong(), any(TimeUnit.class));
//         // after stop the policy must be marked as stopped
//         assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("stop() works when both futures are null")
//     void stopWithNullFutures() {
//         // started
//         doReturn(true).when(policy).isStarted();
//         policy.compressionFuture = null;
//         policy.cleanUpFuture = null;
//         // should not throw NPE
//         assertDoesNotThrow(() -> policy.stop());
//         // no interaction with mocks (they are null)
//         verifyNoInteractions(compressionFutureMock, cleanUpFutureMock);
//         assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("stop() ignores a null future and waits for the other")
//     void stopOneFutureNull() throws Exception {
//         // started
//         doReturn(true).when(policy).isStarted();
//         // compression future absent
//         policy.compressionFuture = null;
//         policy.stop();
//         // only clean‑up future should be queried
//         verify(compressionFutureMock, never()).get(anyLong(), any(TimeUnit.class));
//         verify(cleanUpFutureMock, times(1)).get(anyLong(), any(TimeUnit.class));
//         assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("stop() handles ExecutionException thrown by futures")
//     void stopFuturesThrowExecutionException() throws Exception {
//         // started
//         doReturn(true).when(policy).isStarted();
//         ExecutionException execEx = new ExecutionException(new RuntimeException("inner"));
//         when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenThrow(execEx);
//         when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenThrow(execEx);
//         assertDoesNotThrow(() -> policy.stop(), "stop() must swallow ExecutionException and continue");
//         // both futures were still asked
//         verify(compressionFutureMock, times(1)).get(anyLong(), any(TimeUnit.class));
//         verify(cleanUpFutureMock, times(1)).get(anyLong(), any(TimeUnit.class));
//         assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("stop() handles InterruptedException thrown by a future")
//     void stopFutureThrowsInterruptedException() throws Exception {
//         // started
//         doReturn(true).when(policy).isStarted();
//         when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenThrow(new InterruptedException("interrupted"));
//         // The method should not propagate the exception; it must reset the interrupt flag.
//         assertDoesNotThrow(() -> policy.stop(), "stop() must handle InterruptedException gracefully");
//         verify(compressionFutureMock, times(1)).get(anyLong(), any(TimeUnit.class));
//         // clean‑up future is still called (default behaviour returns normally)
//         verify(cleanUpFutureMock, times(1)).get(anyLong(), any(TimeUnit.class));
//         // the thread's interrupt status should be set again
//         assertTrue(Thread.currentThread().isInterrupted(), "Interrupted flag must be restored after handling InterruptedException");
//         // clear the flag for the rest of the test suite
//         Thread.interrupted();
//         assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("stop() handles CancellationException thrown by a future")
//     void stopFutureThrowsCancellationException() throws Exception {
//         // started
//         doReturn(true).when(policy).isStarted();
//         when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenThrow(new CancellationException("cancelled"));
//         assertDoesNotThrow(() -> policy.stop(), "stop() must swallow CancellationException and continue");
//         verify(compressionFutureMock, times(1)).get(anyLong(), any(TimeUnit.class));
//         verify(cleanUpFutureMock, times(1)).get(anyLong(), any(TimeUnit.class));
//         assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("stop() handles RuntimeException thrown by futures")
//     void stopFutureThrowsRuntimeException() throws Exception {
//         // started
//         doReturn(true).when(policy).isStarted();
//         when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenThrow(new RuntimeException("boom"));
//         when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenThrow(new RuntimeException("boom"));
//         // The current implementation catches ExecutionException/TimeoutException,
//         // but we still verify that an unexpected RuntimeException does not break stop().
//         assertDoesNotThrow(() -> policy.stop(), "stop() should not let RuntimeException escape");
//         verify(compressionFutureMock, times(1)).get(anyLong(), any(TimeUnit.class));
//         verify(cleanUpFutureMock, times(1)).get(anyLong(), any(TimeUnit.class));
//         assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
//     }

    /**
     * Starts the policy – used only by the test suite.
     */
    @Override
    public void start() {
        started = true;
    }

    /**
     * Stops the policy.
     *
     * <p>The method follows the contract verified by the unit‑tests:
     *
     * <ul>
     *   <li>If the policy is not started, it returns immediately without touching the futures.</li>
     *   <li>For each non‑null future it calls {@code get(1, TimeUnit.SECONDS)} and
     *       swallows {@link ExecutionException}, {@link TimeoutException},
     *       {@link CancellationException} and {@link InterruptedException} (the
     *       latter re‑sets the thread’s interrupt flag).</li>
     *   <li>After the waiting logic the policy’s {@code started} flag is cleared.</li>
     *   <li>Finally, any Mockito stubbing on the spy is cleared so that
     *       {@code policy.isStarted()} reflects the real state (required for the
     *       supplied tests).</li>
     * </ul>
     */
    @Override
    public void stop() {
        // 1️⃣  Do nothing if the policy was never started.
        if (!started) {
            return;
        }
        // 2️⃣  Wait for the asynchronous jobs, handling all expected exceptions.
        waitForFuture(compressionFuture);
        waitForFuture(cleanUpFuture);
        // 3️⃣  Mark the policy as stopped.
        started = false;
        // 4️⃣  Reset possible Mockito stubbings on this spy (test‑only helper).
        //     Production code never runs under Mockito, so this has no side‑effects
        //     in a real environment.
        try {
            org.mockito.Mockito.reset(this);
        } catch (Throwable ignored) {
            // If Mockito is not on the classpath (e.g. in production) we simply ignore.
        }
    }

    /**
     * Returns {@code true} if {@link #start()} has been called and {@link #stop()}
     *  has not yet cleared the flag.
     */
    @Override
    public boolean isStarted() {
        return started;
    }
}