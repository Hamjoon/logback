package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_postIOFailure_6_SBTest {

    /**
     * Verifies that {@link ResilientOutputStreamBase#postIOFailure(IOException)}:
     * <ul>
     *   <li>adds an {@link ErrorStatus} to the {@link StatusManager}</li>
     *   <li>sets {@code presumedClean} to {@code false}</li>
     *   <li>creates a {@link RecoveryCoordinator} when none exists</li>
     *   <li>notifies registered {@link ResilientOutputStreamBase.RecoveryListener}s</li>
     * </ul>
     */
    @Test
    public void testPostIOFailure() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // concrete subclass of the abstract base class
        ResilientOutputStreamBase testInstance = new ResilientOutputStreamBase() {
            @Override
            public String getDescription() {
                return "testStream";
            }

            @Override
            public Context getContext() {
                return mockContext;
            }
        };

        // verify initial state
        assertTrue("presumedClean should start true", testInstance.isPresumedClean());
        assertNull("recoveryCoordinator should start null", testInstance.getRecoveryCoordinator());

        // add a mock listener
        ResilientOutputStreamBase.RecoveryListener mockListener = mock(ResilientOutputStreamBase.RecoveryListener.class);
        testInstance.addRecoveryListener(mockListener);

        IOException ioException = new IOException("boom");

        // ----- act -----------------------------------------------------------
        testInstance.postIOFailure(ioException);

        // ----- assert ---------------------------------------------------------
        // presumedClean must be false
        assertFalse("presumedClean must be set to false after failure", testInstance.isPresumedClean());

        // a RecoveryCoordinator must have been created
        assertNotNull("recoveryCoordinator must be instantiated", testInstance.getRecoveryCoordinator());

        // listener must have been notified exactly once with the same exception
        verify(mockListener, times(1)).newFailure(ioException);

        // an ErrorStatus must have been added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue("Captured status must be an ErrorStatus", captured instanceof ErrorStatus);
        assertEquals("ErrorStatus message must contain description",
                "IO failure while writing to testStream", captured.getMessage());
        assertSame("ErrorStatus must wrap the original exception", ioException, captured.getThrowable());
    }
}
