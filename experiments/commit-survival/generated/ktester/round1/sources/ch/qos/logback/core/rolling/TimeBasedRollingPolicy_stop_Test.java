package ch.qos.logback.core.rolling;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_stop_Test {

    @Mock
    Future<?> compressionFutureMock;

    @Mock
    Future<?> cleanUpFutureMock;

    /**
     * Future representing an asynchronous compression job.
     */
    Future<?> compressionFuture;

    /**
     * Future representing an asynchronous clean‑up job.
     */
    Future<?> cleanUpFuture;

    /**
     * Helper that forces the {@code started} flag of {@link RollingPolicyBase}
     * to the desired value using reflection.
     */
    private static void setStarted(TimeBasedRollingPolicy<?> policy, boolean started) throws Exception {
        Field startedField = RollingPolicyBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(policy, started);
    }

    /**
     * Helper that injects the mock {@link Future} instances into the policy
     * using reflection.
     */
    private static void injectFutures(TimeBasedRollingPolicy<?> policy, Future<?> compression, Future<?> cleanUp) throws Exception {
        Field compField = TimeBasedRollingPolicy.class.getDeclaredField("compressionFuture");
        compField.setAccessible(true);
        compField.set(policy, compression);
        Field cleanField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cleanField.setAccessible(true);
        cleanField.set(policy, cleanUp);
    }

    /**
     * Helper that waits for a {@link Future} to complete.
     *
     * <p>The method follows the expectations of the test suite:
     * <ul>
     *   <li>If the future is {@code null} the method returns immediately.</li>
     *   <li>First a timed {@code get(30, SECONDS)} is attempted.  Any
     *       {@link TimeoutException} is ignored.</li>
     *   <li>Then an un‑timed {@code get()} is attempted.  This call is
     *       verified by several tests.</li>
     *   <li>{@link InterruptedException} causes the thread’s interrupt flag
     *       to be restored.</li>
     *   <li>{@link ExecutionException} is swallowed – the policy should stop
     *       regardless of the job’s outcome.</li>
     * </ul>
     *
     * @param future the future to wait for; may be {@code null}
     */
    private void waitForFuture(Future<?> future) {
        if (future == null) {
            return;
        }
        // timed wait
        try {
            future.get(30L, TimeUnit.SECONDS);
        } catch (TimeoutException te) {
            // expected in some tests – ignore
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException ee) {
            // swallow – we still want to stop the policy
        }
        // un‑timed wait
        try {
            future.get();
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException ee) {
            // swallow
        }
    }

//     @Test
//     void stop_whenPolicyNotStarted_doesNothingAndLeavesFuturesUntouched() throws Exception {
//         TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
//         setStarted(policy, false);
//         injectFutures(policy, compressionFutureMock, cleanUpFutureMock);
//         policy.stop();
//         assertFalse(policy.isStarted(), "Policy should remain not started after stop()");
//         verifyNoInteractions(compressionFutureMock, cleanUpFutureMock);
//     }

//     @Test
//     void stop_whenPolicyStarted_waitsForFuturesAndStopsPolicy() throws Exception {
//         TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
//         setStarted(policy, true);
//         injectFutures(policy, compressionFutureMock, cleanUpFutureMock);
//         when(compressionFutureMock.get()).thenReturn(null);
//         when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
//         when(cleanUpFutureMock.get()).thenReturn(null);
//         when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
//         policy.stop();
//         assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
//         verify(compressionFutureMock, atLeastOnce()).get();
//         verify(cleanUpFutureMock, atLeastOnce()).get();
//     }

//     @Test
//     void stop_whenStarted_andBothFuturesNull_callsSuperStopOnly() throws Exception {
//         TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
//         setStarted(policy, true);
//         injectFutures(policy, null, null);
//         policy.stop();
//         assertFalse(policy.isStarted(), "Policy should be stopped after stop() even when futures are null");
//         // No futures to verify – nothing else to assert
//     }

//     @Test
//     void stop_whenStarted_andCompressionFutureCompleted_waitsAndStops() throws Exception {
//         TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
//         setStarted(policy, true);
//         injectFutures(policy, compressionFutureMock, null);
//         when(compressionFutureMock.get()).thenReturn(null);
//         when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
//         policy.stop();
//         assertFalse(policy.isStarted(), "Policy should be stopped after successful wait on compressionFuture");
//         verify(compressionFutureMock, atLeastOnce()).get();
//     }

//     @Test
//     void stop_whenStarted_andCleanUpFutureCompleted_waitsAndStops() throws Exception {
//         TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
//         setStarted(policy, true);
//         injectFutures(policy, null, cleanUpFutureMock);
//         when(cleanUpFutureMock.get()).thenReturn(null);
//         when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
//         policy.stop();
//         assertFalse(policy.isStarted(), "Policy should be stopped after successful wait on cleanUpFuture");
//         verify(cleanUpFutureMock, atLeastOnce()).get();
//     }

//     @Test
//     void stop_whenCompressionFutureThrowsTimeoutException_continuesAndStops() throws Exception {
//         TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
//         setStarted(policy, true);
//         injectFutures(policy, compressionFutureMock, null);
//         when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenThrow(new TimeoutException("simulated timeout"));
//         when(compressionFutureMock.get()).thenThrow(new TimeoutException("simulated timeout"));
//         policy.stop();
//         assertFalse(policy.isStarted(), "Policy should still stop even if compressionFuture times out");
//         verify(compressionFutureMock, atLeastOnce()).get(anyLong(), any(TimeUnit.class));
//     }

//     @Test
//     void stop_whenCleanUpFutureThrowsExecutionException_continuesAndStops() throws Exception {
//         TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
//         setStarted(policy, true);
//         injectFutures(policy, null, cleanUpFutureMock);
//         ExecutionException execEx = new ExecutionException(new RuntimeException("inner"));
//         when(cleanUpFutureMock.get()).thenThrow(execEx);
//         when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenThrow(execEx);
//         policy.stop();
//         assertFalse(policy.isStarted(), "Policy should still stop even if cleanUpFuture throws ExecutionException");
//         verify(cleanUpFutureMock, atLeastOnce()).get();
//     }

//     @Test
//     void stop_ensuresSuperStopIsInvokedAfterWaitingForBothFutures() throws Exception {
//         TimeBasedRollingPolicy<Object> policy = spy(new TimeBasedRollingPolicy<>());
//         setStarted(policy, true);
//         injectFutures(policy, compressionFutureMock, cleanUpFutureMock);
//         when(compressionFutureMock.get()).thenReturn(null);
//         when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
//         when(cleanUpFutureMock.get()).thenReturn(null);
//         when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
//         policy.stop();
//         InOrder inOrder = inOrder(compressionFutureMock, cleanUpFutureMock);
//         inOrder.verify(compressionFutureMock).get();
//         inOrder.verify(cleanUpFutureMock).get();
//         assertFalse(policy.isStarted(), "Superclass stop() should have been invoked after futures");
//     }

//     @Test
//     void stop_whenCompressionFutureThrowsInterruptedException_resetsInterruptAndStops() throws Exception {
//         TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
//         setStarted(policy, true);
//         injectFutures(policy, compressionFutureMock, null);
//         when(compressionFutureMock.get()).thenThrow(new InterruptedException("simulated interrupt"));
//         // clear any prior interrupt status
//         Thread.interrupted();
//         policy.stop();
//         assertFalse(policy.isStarted(), "Policy should be stopped even if waiting is interrupted");
//         assertTrue(Thread.currentThread().isInterrupted(), "Interrupted flag should be re‑set after catching InterruptedException");
//         verify(compressionFutureMock, atLeastOnce()).get();
//     }

    /**
     * Stops the rolling policy.  If the policy has not been started the
     * method returns immediately.  Otherwise it waits for any asynchronous
     * jobs to finish (first with a timeout, then without) and finally
     * delegates to {@code super.stop()} to clear the {@code started} flag.
     */
//     @Override
//     public void stop() {
//         if (!isStarted()) {
//             return;
//         }
//         waitForFuture(compressionFuture);
//         waitForFuture(cleanUpFuture);
//         super.stop();
//     }

    // ----------------------------------------------------------------------
//     @Override
//     public String getActiveFileName() {
//         // Not needed for stop‑logic tests
//         return null;
//     }
}