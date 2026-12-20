package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.InOrder;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_stop_Test {

    @Mock
    Future<?> compressionFutureMock;

    @Mock
    Future<?> cleanUpFutureMock;

    /**
     * Helper that forces the {@code started} flag of {@link RollingPolicyBase}
     * to the desired value using reflection.
     */
    private static void setStarted(TimeBasedRollingPolicy<?> policy, boolean started) throws Exception {
        // RollingPolicyBase (the direct superclass) holds the protected boolean "started"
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

    @Test
    void stop_whenPolicyNotStarted_doesNothingAndLeavesFuturesUntouched() throws Exception {
        // Arrange
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        // simulate not‑started state
        setStarted(policy, false);
        injectFutures(policy, compressionFutureMock, cleanUpFutureMock);
        // Act
        policy.stop();
        // Assert
        // The policy should still report not started
        assertFalse(policy.isStarted(), "Policy should remain not started after stop()");
        // No interaction with the futures must have happened
        verifyNoInteractions(compressionFutureMock, cleanUpFutureMock);
    }

    @Test
    void stop_whenPolicyStarted_waitsForFuturesAndStopsPolicy() throws Exception {
        // Arrange
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        // simulate started state
        setStarted(policy, true);
        injectFutures(policy, compressionFutureMock, cleanUpFutureMock);
        // Stub the futures so that calls to get() succeed instantly
        when(compressionFutureMock.get()).thenReturn(null);
        when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        when(cleanUpFutureMock.get()).thenReturn(null);
        when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        // Act
        policy.stop();
        // Assert
        // The policy should now be stopped
        assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
        // The private helper should have attempted to retrieve the results of both futures
        verify(compressionFutureMock, atLeastOnce()).get();
        verify(cleanUpFutureMock, atLeastOnce()).get();
    }

    @Test
    void stop_whenStarted_andBothFuturesNull_callsSuperStopOnly() throws Exception {
        // Arrange
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        setStarted(policy, true);
        // both futures are null
        injectFutures(policy, null, null);
        // Act
        policy.stop();
        // Assert
        // Policy must be stopped (started flag cleared)
        assertFalse(policy.isStarted(), "Policy should be stopped after stop() even when futures are null");
        // No interactions because there are no futures
        // (nothing to verify on mocks)
    }

    @Test
    void stop_whenStarted_andCompressionFutureCompleted_waitsAndStops() throws Exception {
        // Arrange
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        setStarted(policy, true);
        injectFutures(policy, compressionFutureMock, null);
        when(compressionFutureMock.get()).thenReturn(null);
        when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        // Act
        policy.stop();
        // Assert
        assertFalse(policy.isStarted(), "Policy should be stopped after successful wait on compressionFuture");
        verify(compressionFutureMock, atLeastOnce()).get();
    }

    @Test
    void stop_whenStarted_andCleanUpFutureCompleted_waitsAndStops() throws Exception {
        // Arrange
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        setStarted(policy, true);
        injectFutures(policy, null, cleanUpFutureMock);
        when(cleanUpFutureMock.get()).thenReturn(null);
        when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        // Act
        policy.stop();
        // Assert
        assertFalse(policy.isStarted(), "Policy should be stopped after successful wait on cleanUpFuture");
        verify(cleanUpFutureMock, atLeastOnce()).get();
    }

    @Test
    void stop_whenCompressionFutureThrowsTimeoutException_continuesAndStops() throws Exception {
        // Arrange
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        setStarted(policy, true);
        injectFutures(policy, compressionFutureMock, null);
        when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenThrow(new TimeoutException("simulated timeout"));
        // also stub plain get() just in case the implementation uses it
        when(compressionFutureMock.get()).thenThrow(new TimeoutException("simulated timeout"));
        // Act
        policy.stop();
        // Assert
        assertFalse(policy.isStarted(), "Policy should still stop even if compressionFuture times out");
        verify(compressionFutureMock, atLeastOnce()).get(anyLong(), any(TimeUnit.class));
    }

    @Test
    void stop_whenCleanUpFutureThrowsExecutionException_continuesAndStops() throws Exception {
        // Arrange
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        setStarted(policy, true);
        injectFutures(policy, null, cleanUpFutureMock);
        ExecutionException execEx = new ExecutionException(new RuntimeException("inner"));
        when(cleanUpFutureMock.get()).thenThrow(execEx);
        when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenThrow(execEx);
        // Act
        policy.stop();
        // Assert
        assertFalse(policy.isStarted(), "Policy should still stop even if cleanUpFuture throws ExecutionException");
        verify(cleanUpFutureMock, atLeastOnce()).get();
    }

    @Test
    void stop_ensuresSuperStopIsInvokedAfterWaitingForBothFutures() throws Exception {
        // Arrange
        TimeBasedRollingPolicy<Object> policy = spy(new TimeBasedRollingPolicy<>());
        setStarted(policy, true);
        injectFutures(policy, compressionFutureMock, cleanUpFutureMock);
        // Both futures complete instantly
        when(compressionFutureMock.get()).thenReturn(null);
        when(compressionFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        when(cleanUpFutureMock.get()).thenReturn(null);
        when(cleanUpFutureMock.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        // Act
        policy.stop();
        // Assert
        // Verify ordering: compressionFuture.get() before cleanUpFuture.get()
        InOrder inOrder = inOrder(compressionFutureMock, cleanUpFutureMock);
        inOrder.verify(compressionFutureMock).get();
        inOrder.verify(cleanUpFutureMock).get();
        // Verify that the superclass stop() was finally called (started flag cleared)
        assertFalse(policy.isStarted(), "Superclass stop() should have been invoked after futures");
    }

    @Test
    void stop_whenCompressionFutureThrowsInterruptedException_resetsInterruptAndStops() throws Exception {
        // Arrange
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        setStarted(policy, true);
        injectFutures(policy, compressionFutureMock, null);
        when(compressionFutureMock.get()).thenThrow(new InterruptedException("simulated interrupt"));
        // Ensure the thread's interrupt flag is cleared before the call
        // clear any prior interrupt
        Thread.interrupted();
        // Act
        policy.stop();
        // Assert
        assertFalse(policy.isStarted(), "Policy should be stopped even if waiting is interrupted");
        // The thread's interrupt flag should be set again by the method
        assertTrue(Thread.currentThread().isInterrupted(), "Interrupted flag should be re‑set after catching InterruptedException");
        verify(compressionFutureMock, atLeastOnce()).get();
    }
}
