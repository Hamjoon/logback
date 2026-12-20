package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_addRecoveryListener_1_SBTest {

    /**
     * A minimal concrete subclass that exposes the protected fireRecovery* methods
     * so that we can verify that a registered {@link RecoveryListener} is invoked.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        // expose the protected fire methods for the test
        void triggerRecoveryStarted() {
            fireRecoveryStarted();
        }

        void triggerRecoveryCompleted() {
            fireRecoveryCompleted();
        }

        // -----------------------------------------------------------------
        // Required abstract implementations from ResilientOutputStreamBase
        // -----------------------------------------------------------------
        @Override
        protected OutputStream openNewOutputStream() {
            // No real I/O – return a dummy OutputStream that discards data
            return new OutputStream() {
                @Override
                public void write(int b) {
                    // discard
                }
            };
        }

        @Override
        protected void writeImpl(byte[] b, int off, int len) {
            // no actual I/O
        }

        @Override
        public void close() {
            // no actual I/O
        }

        @Override
        public void flush() {
            // no actual I/O
        }
    }

    @Test
    public void testAddRecoveryListener() {
        // Arrange – create the test subject and a mock Context/StatusManager to avoid NPEs inside the base class
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        ros.setContext(mockContext);

        // Create a mock RecoveryListener
        ResilientOutputStreamBase.RecoveryListener listener =
                mock(ResilientOutputStreamBase.RecoveryListener.class);

        // Act – add the listener and trigger the recovery callbacks
        ros.addRecoveryListener(listener);
        ros.triggerRecoveryStarted();
        ros.triggerRecoveryCompleted();

        // Assert – the listener should have received exactly one call for each callback
        verify(listener, times(1)).recoveryStarted();
        verify(listener, times(1)).recoveryCompleted();
        // No other interactions should have occurred
        verifyNoMoreInteractions(listener);
    }
}
