package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addError_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    // The object that will act as the origin for the ContextAwareImpl instance
    private final Object origin = new Object();

    // System under test
    private ContextAwareImpl contextAwareImpl;

    private final Context context;

    @BeforeEach
    void setupBeforeEach() {
        // By default the mock context returns a mock StatusManager.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the ContextAwareImpl instance with the mocked Context and the dummy origin.
        contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests
        reset(mockContext, mockStatusManager);
    }

    @Test
    void addError_ShouldCreateErrorStatusAndDelegateToStatusManager() {
        // GIVEN
        String errorMessage = "Something went wrong";
        // WHEN
        contextAwareImpl.addError(errorMessage);
        // THEN
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof ErrorStatus, "The captured status should be an instance of ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertEquals(errorMessage, errorStatus.getMessage(), "ErrorStatus should contain the original message");
        assertEquals(origin, errorStatus.getOrigin(), "ErrorStatus should contain the same origin object supplied to ContextAwareImpl");
    }

    @Test
    void addError_NullMessage_ShouldThrowNullPointerException() {
        // GIVEN
        String nullMessage = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> contextAwareImpl.addError(nullMessage), "Calling addError(null) should throw NullPointerException");
    }

    @Test
    void addError_NoStatusManager_ShouldPropagateIllegalStateException() {
        // GIVEN
        // Simulate a Context that does not provide a StatusManager
        when(mockContext.getStatusManager()).thenReturn(null);
        // Re‑create the SUT so it picks up the new mock behaviour
        contextAwareImpl = new ContextAwareImpl(mockContext, origin);
        String errorMessage = "sample error";
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> contextAwareImpl.addError(errorMessage), "If the Context has no StatusManager, addError should propagate IllegalStateException");
    }

//     @Override
//     public Context getContext() {
//         return context;
//     }

//     @Override
//     public void setContext(Context context) {
//         // This simple implementation does not support changing the context after construction.
//         // The method is present only to fulfil the interface contract.
//         throw new UnsupportedOperationException("Changing the context is not supported");
//     }

//     @Override
//     public Object getOrigin() {
//         return origin;
//     }

//     @Override
//     public void addInfo(String msg) {
//         addInfo(msg, null);
//     }

//     @Override
//     public void addInfo(String msg, Throwable ex) {
//         if (msg == null) {
//             throw new NullPointerException("msg");
//         }
//         StatusManager sm = context.getStatusManager();
//         if (sm == null) {
//             throw new IllegalStateException("Context has no StatusManager");
//         }
//         sm.add(new InfoStatus(msg, origin, ex));
//     }

//     @Override
//     public void addWarn(String msg) {
//         addWarn(msg, null);
//     }

//     @Override
//     public void addWarn(String msg, Throwable ex) {
//         if (msg == null) {
//             throw new NullPointerException("msg");
//         }
//         StatusManager sm = context.getStatusManager();
//         if (sm == null) {
//             throw new IllegalStateException("Context has no StatusManager");
//         }
//         sm.add(new WarnStatus(msg, origin, ex));
//     }

//     @Override
//     public void addError(String msg) {
//         addError(msg, null);
//     }

//     @Override
//     public void addError(String msg, Throwable ex) {
//         if (msg == null) {
//             throw new NullPointerException("msg");
//         }
//         StatusManager sm = context.getStatusManager();
//         if (sm == null) {
//             throw new IllegalStateException("Context has no StatusManager");
//         }
//         sm.add(new ErrorStatus(msg, origin, ex));
//     }

//     @Override
//     public void addStatus(Status status) {
//         if (status == null) {
//             throw new NullPointerException("status");
//         }
//         StatusManager sm = context.getStatusManager();
//         if (sm == null) {
//             throw new IllegalStateException("Context has no StatusManager");
//         }
//         sm.add(status);
//     }
}