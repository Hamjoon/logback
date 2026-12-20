package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_postIOFailure_6_SBTest {

    @Test
    public void testPostIOFailure() {
        // ----- arrange -------------------------------------------------------
        // mock the Logback context and its status manager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // mock a recovery listener
        RecoveryCoordinator.RecoveryListener mockListener = mock(RecoveryCoordinator.RecoveryListener.class);

        // concrete instance of the abstract class
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public String getDescription() {
                return "test-output-stream";
            }

            @Override
            public Context getContext() {
                return mockContext;
            }
        };

        // initialise the protected fields that the method touches
        ros.recoveryListeners = new ArrayList<>();
        ros.recoveryListeners.add(mockListener);
        // make sure the status count is below the limit (default limit is 5)
        ros.statusCount = 0;

        IOException ioException = new IOException("boom");

        // ----- act -----------------------------------------------------------
        ros.postIOFailure(ioException);

        // ----- assert --------------------------------------------------------
        // 1. presumedClean must be set to false
        assertFalse("presumedClean should be false after failure", ros.presumedClean);

        // 2. a RecoveryCoordinator must have been created
        assertNotNull("recoveryCoordinator should be instantiated", ros.recoveryCoordinator);

        // 3. the listener must have been notified of the failure
        verify(mockListener, times(1)).newFailure(ioException);

        // 4. an ErrorStatus must have been added to the StatusManager
        ArgumentCaptor<ErrorStatus> statusCaptor = ArgumentCaptor.forClass(ErrorStatus.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        ErrorStatus capturedStatus = statusCaptor.getValue();
        assertNotNull("ErrorStatus should not be null", capturedStatus);
        assertTrue("ErrorStatus message should contain description",
                capturedStatus.getMessage().contains("IO failure while writing to test-output-stream"));
        assertSame("ErrorStatus should reference the failing object", ros, capturedStatus.getOrigin());
        assertSame("ErrorStatus should wrap the original exception", ioException, capturedStatus.getThrowable());
    }
}
