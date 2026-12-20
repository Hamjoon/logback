package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusUtil_addError_6_SBTest {

    @Test
    public void testAddError() {
        // Create mocks for Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Mock a caller that implements ContextAware and returns the mocked Context
        ContextAware mockCaller = mock(ContextAware.class);
        when(mockCaller.getContext()).thenReturn(mockContext);

        // Test data
        String message = "Something went wrong";
        Throwable throwable = new IllegalArgumentException("illegal argument");

        // Invoke the method under test
        StatusUtil.addError(mockCaller, message, throwable);

        // Capture the ErrorStatus that was added to the manager
        ArgumentCaptor<ErrorStatus> captor = ArgumentCaptor.forClass(ErrorStatus.class);
        verify(mockManager, times(1)).add(captor.capture());

        ErrorStatus capturedStatus = captor.getValue();

        // Verify the captured status contains the expected information
        assertNotNull("Captured status should not be null", capturedStatus);
        assertEquals("Message should match", message, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance", throwable, capturedStatus.getThrowable());
        assertSame("Caller should be the same instance", mockCaller, capturedStatus.getOrigin());
        // The status level for ErrorStatus is always ERROR (value 2)
        assertEquals("Level should be ERROR (2)", 2, capturedStatus.getLevel());
    }
}
