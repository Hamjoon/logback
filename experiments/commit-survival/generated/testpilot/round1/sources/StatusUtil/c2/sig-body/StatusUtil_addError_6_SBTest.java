package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusUtil_addError_6_SBTest {

    @Test
    public void testAddError() {
        // Preserve the original context (if any) so we don't pollute other tests
        Context originalContext = StatusUtil.getContext();

        // Create mocks
        Context mockContext = mock(Context.class);
        StatusManager mockManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Install the mock context
        StatusUtil.setContext(mockContext);

        try {
            // Prepare test data
            Object caller = this;
            String message = "Something went wrong";
            Throwable throwable = new IllegalArgumentException("illegal argument");

            // Invoke the method under test
            StatusUtil.addError(caller, message, throwable);

            // Capture the status that was added to the manager
            ArgumentCaptor<ErrorStatus> captor = ArgumentCaptor.forClass(ErrorStatus.class);
            verify(mockManager, times(1)).add(captor.capture());

            ErrorStatus capturedStatus = captor.getValue();

            // Verify the captured status contains the expected information
            assertNotNull("Captured status should not be null", capturedStatus);
            assertEquals("Message should match", message, capturedStatus.getMessage());
            assertSame("Throwable should be the same instance", throwable, capturedStatus.getThrowable());
            assertSame("Caller should be the same instance", caller, capturedStatus.getOrigin());
            // The status level for ErrorStatus is always ERROR (value 2)
            assertEquals("Level should be ERROR (2)", 2, capturedStatus.getLevel());
        } finally {
            // Restore the original context to avoid side‑effects
            StatusUtil.setContext(originalContext);
        }
    }
}
