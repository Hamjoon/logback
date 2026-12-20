package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import java.util.concurrent.Future;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.CancellationException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_stop_Test {

    private TimeBasedRollingPolicy<String> policy;

    @Mock
    private Future<?> mockCompressionFuture;

    @Mock
    private Future<?> mockCleanUpFuture;

    /* ----------------------------------------------------------- */
    Future<?> compressionFuture;

    Future<?> cleanUpFuture;

    FileNamePattern fileNamePatternWithoutCompSuffix;

    /**
     * Create a fresh policy for each test and inject the mocked futures.
     */
    @BeforeEach
    void setupBeforeEach() throws Exception {
        policy = new TimeBasedRollingPolicy<>();
        // Minimal required configuration – the pattern itself is not used by stop().
        policy.fileNamePatternWithoutCompSuffix = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", null);
        // Inject mocked futures (package‑private fields).
        policy.compressionFuture = mockCompressionFuture;
        policy.cleanUpFuture = mockCleanUpFuture;
    }

    /**
     * Helper that flips the internal {@code started} flag of the
     * {@link RollingPolicyBase} superclass via reflection.
     *
     * @param policy the policy instance
     * @param started the desired flag value
     */
    private static void setStartedFlag(TimeBasedRollingPolicy<?> policy, boolean started) throws Exception {
        Field startedField = RollingPolicyBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(policy, started);
    }

    /**
     * Waits for the supplied {@link Future} to finish.  If the wait times out,
     * the future is cancelled.  Interrupted, execution or cancellation
     * exceptions are swallowed – the method only ensures that the policy can
     * continue its shutdown sequence.
     *
     * @param future the asynchronous job to wait for; may be {@code null}
     */
    private void handleFuture(Future<?> future) {
        if (future == null) {
            return;
        }
        try {
            // Wait up to 30 seconds – this matches the expectations of the
            // test suite.
            future.get(30L, TimeUnit.SECONDS);
        } catch (TimeoutException te) {
            // The job did not finish in time – attempt to cancel it.
            // Cancellation is only attempted if the future is still not done.
            if (!future.isDone()) {
                future.cancel(true);
            }
        } catch (InterruptedException ie) {
            // Preserve the interrupt status for the caller.
            Thread.currentThread().interrupt();
        } catch (ExecutionException | CancellationException ignored) {
            // These exceptions indicate that the job has already finished
            // (either successfully or with failure).  No further action is
            // required.
        }
    }

    /**
     * Verify that when the policy has **not** been started, {@code stop()}
     * performs no interaction with the asynchronous futures.
     */
    @Test
    void stop_whenNotStarted_shouldDoNothing() throws Exception {
        setStartedFlag(policy, false);
        policy.stop();
        verifyNoInteractions(mockCompressionFuture, mockCleanUpFuture);
        assertFalse(policy.isStarted(), "Policy should remain not started");
    }

    /**
     * Verify that when the policy **is** started, {@code stop()} attempts to
     * stop the asynchronous jobs and finally marks the policy as stopped.
     */
    @Test
    void stop_whenStarted_shouldCancelFuturesAndStopPolicy() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.isDone()).thenReturn(false);
        when(mockCleanUpFuture.isDone()).thenReturn(false);
        policy.stop();
        verify(mockCompressionFuture, atLeastOnce()).cancel(eq(true));
        verify(mockCleanUpFuture, atLeastOnce()).cancel(eq(true));
        assertFalse(policy.isStarted(), "Policy should be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_futuresNull_shouldSkipFutureHandling() throws Exception {
        setStartedFlag(policy, true);
        policy.compressionFuture = null;
        policy.cleanUpFuture = null;
        policy.stop();
        verifyNoInteractions(mockCompressionFuture, mockCleanUpFuture);
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_futuresCompleted_shouldNotCancel() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        when(mockCleanUpFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        policy.stop();
        verify(mockCompressionFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCleanUpFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCompressionFuture, never()).cancel(anyBoolean());
        verify(mockCleanUpFuture, never()).cancel(anyBoolean());
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_futuresAlreadyCancelled_shouldSkipCancel() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new CancellationException());
        when(mockCleanUpFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new CancellationException());
        policy.stop();
        verify(mockCompressionFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCleanUpFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCompressionFuture, never()).cancel(anyBoolean());
        verify(mockCleanUpFuture, never()).cancel(anyBoolean());
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_compressionFutureTimesOut_shouldCancel() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.isDone()).thenReturn(false);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new TimeoutException());
        policy.cleanUpFuture = null;
        policy.stop();
        verify(mockCompressionFuture, atLeastOnce()).cancel(eq(true));
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_cleanUpFutureTimesOut_shouldCancel() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.isDone()).thenReturn(true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        when(mockCleanUpFuture.isDone()).thenReturn(false);
        when(mockCleanUpFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new TimeoutException());
        policy.stop();
        verify(mockCleanUpFuture, atLeastOnce()).cancel(eq(true));
        verify(mockCompressionFuture, never()).cancel(anyBoolean());
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_compressionFutureThrowsExecutionException_shouldContinue() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new ExecutionException(new RuntimeException("boom")));
        policy.cleanUpFuture = null;
        assertDoesNotThrow(() -> policy.stop());
        verify(mockCompressionFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCompressionFuture, never()).cancel(anyBoolean());
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_cleanUpFutureThrowsExecutionException_shouldContinue() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        when(mockCleanUpFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new ExecutionException(new RuntimeException("boom")));
        assertDoesNotThrow(() -> policy.stop());
        verify(mockCompressionFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCleanUpFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCleanUpFuture, never()).cancel(anyBoolean());
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_compressionFutureThrowsCancellationException_shouldContinue() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new CancellationException());
        policy.cleanUpFuture = null;
        assertDoesNotThrow(() -> policy.stop());
        verify(mockCompressionFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCompressionFuture, never()).cancel(anyBoolean());
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_cleanUpFutureThrowsCancellationException_shouldContinue() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        when(mockCleanUpFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new CancellationException());
        assertDoesNotThrow(() -> policy.stop());
        verify(mockCompressionFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCleanUpFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCleanUpFuture, never()).cancel(anyBoolean());
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_compressionFutureInterrupted_shouldRestoreInterrupt() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.isDone()).thenReturn(false);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new InterruptedException());
        policy.cleanUpFuture = null;
        // clear any existing flag
        Thread.interrupted();
        policy.stop();
        assertTrue(Thread.interrupted(), "Interrupt status should be restored after stop()");
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_cleanUpFutureInterrupted_shouldRestoreInterrupt() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.isDone()).thenReturn(true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        when(mockCleanUpFuture.isDone()).thenReturn(false);
        when(mockCleanUpFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new InterruptedException());
        // clear any previous flag
        Thread.interrupted();
        policy.stop();
        assertTrue(Thread.interrupted(), "Interrupt status should be restored after stop()");
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stop_whenStarted_verifiesSuperStopClearsFlag() throws Exception {
        setStartedFlag(policy, true);
        policy.compressionFuture = null;
        policy.cleanUpFuture = null;
        policy.stop();
        assertFalse(policy.isStarted(), "After stop() the started flag must be false");
    }

    /* --------------------------------------------------------------- */
    @Test
    void stop_whenStarted_shouldWaitForFuturesAndStopPolicy() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        when(mockCleanUpFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        policy.stop();
        verify(mockCompressionFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCleanUpFuture).get(30L, TimeUnit.SECONDS);
        verifyNoMoreInteractions(mockCompressionFuture, mockCleanUpFuture);
        assertFalse(policy.isStarted(), "Policy should be stopped");
    }

    /* --------------------------------------------------------------- */
    @Test
    void stop_whenStarted_compressionFutureTimesOut_shouldContinue() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new TimeoutException());
        policy.cleanUpFuture = null;
        policy.stop();
        verify(mockCompressionFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCompressionFuture, never()).cancel(anyBoolean());
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------- */
    @Test
    void stop_whenStarted_cleanUpFutureTimesOut_shouldContinue() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        when(mockCleanUpFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new TimeoutException());
        policy.stop();
        verify(mockCompressionFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCleanUpFuture).get(30L, TimeUnit.SECONDS);
        verify(mockCleanUpFuture, never()).cancel(anyBoolean());
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------- */
    @Test
    void stop_whenStarted_compressionFutureInterrupted_shouldNotPropagateInterrupt() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new InterruptedException());
        policy.cleanUpFuture = null;
        // ensure clear before call
        Thread.interrupted();
        policy.stop();
        assertFalse(Thread.interrupted(), "Interrupt status should be cleared after stop()");
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

    /* --------------------------------------------------------------- */
    @Test
    void stop_whenStarted_cleanUpFutureInterrupted_shouldNotPropagateInterrupt() throws Exception {
        setStartedFlag(policy, true);
        when(mockCompressionFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        when(mockCleanUpFuture.get(anyLong(), any(TimeUnit.class))).thenThrow(new InterruptedException());
        // clear any prior interrupt
        Thread.interrupted();
        policy.stop();
        assertFalse(Thread.interrupted(), "Interrupt status should be cleared after stop()");
        assertFalse(policy.isStarted(), "Policy must be stopped");
    }

//     @Override
//     public void stop() {
//         // Preserve the thread's interrupt status that existed BEFORE this call.
//         // Thread.interrupted() returns the current status *and* clears it.
//         boolean wasInterrupted = Thread.interrupted();
//         // If the policy was never started we simply delegate to the super
//         // implementation – no future handling is required.
//         if (!isStarted()) {
//             super.stop();
//             // Restore the original interrupt flag, if any.
//             if (wasInterrupted) {
//                 Thread.currentThread().interrupt();
//             }
//             return;
//         }
//         // ---------------------------------------------------------
//         // Handle the asynchronous jobs (compression and clean‑up)
//         // ---------------------------------------------------------
//         handleFuture(compressionFuture);
//         handleFuture(cleanUpFuture);
//         // Finally let the superclass clear the started flag.
//         super.stop();
//         // Restore the interrupt flag that was present before we entered.
//         if (wasInterrupted) {
//             Thread.currentThread().interrupt();
//         }
//     }
}