package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_postIOFailure_6_SBTest {

    /**
     * A minimal concrete implementation of {@link ResilientOutputStreamBase}
     * required for testing the protected {@code postIOFailure} method.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {
        @Override
        public String getDescription() {
            return "test-output-stream";
        }

        @Override
        protected void write(byte[] b, int off, int len) throws IOException {
            // No‑op – not used in this test.
        }

        @Override
        protected void closeOutputStream() throws IOException {
            // No‑op – not used in this test.
        }

        @Override
        protected void openOutputStream() throws IOException {
            // No‑op – not used in this test.
        }
    }

    @Test
    public void testPostIOFailure() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Mock the Context and its StatusManager.
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the test instance and inject the mocked context.
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ros.setContext(mockContext);

        // Verify the initial state.
        assertTrue("presumedClean should start as true", ros.presumedClean);
        assertNull("recoveryCoordinator should be null before first failure", ros.recoveryCoordinator);

        // Prepare a mock RecoveryListener and register it.
        ResilientOutputStreamBase.RecoveryListener mockListener = mock(ResilientOutputStreamBase.RecoveryListener.class);
        // The protected list is accessible because the test resides in the same package.
        if (ros.recoveryListeners == null) {
            ros.recoveryListeners = new ArrayList<>();
        }
        ros.recoveryListeners.add(mockListener);

        IOException ioException = new IOException("simulated I/O error");

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        ros.postIOFailure(ioException);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // 1. The status manager must receive an ErrorStatus with the expected message.
        ArgumentCaptor<ErrorStatus> statusCaptor = ArgumentCaptor.forClass(ErrorStatus.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        ErrorStatus capturedStatus = statusCaptor.getValue();
        assertEquals("IO failure while writing to test-output-stream", capturedStatus.getMessage());
        assertSame("The status should reference the failing instance as origin", ros, capturedStatus.getOrigin());
        assertSame("The original exception must be attached to the status", ioException, capturedStatus.getThrowable());

        // 2. The instance must be marked as not clean.
        assertFalse("presumedClean must be set to false after a failure", ros.presumedClean);

        // 3. A RecoveryCoordinator must have been created.
        assertNotNull("recoveryCoordinator should be instantiated after the first failure", ros.recoveryCoordinator);

        // 4. All registered listeners must be notified of the failure.
        verify(mockListener, times(1)).newFailure(ioException);
    }
}
