package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusUtil_addError_6_STest {

    @Test
    public void testAddError() {
        // Arrange
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        String expectedMessage = "test error";
        RuntimeException expectedThrowable = new RuntimeException("cause");

        // Act
        // StatusUtil.addError is an instance method in this version of Logback,
        // so we need to create an instance before invoking it.
        StatusUtil statusUtil = new StatusUtil();
        statusUtil.addError(mockContext, expectedMessage, expectedThrowable);

        // Assert
        ArgumentCaptor<ErrorStatus> captor = ArgumentCaptor.forClass(ErrorStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        ErrorStatus capturedStatus = captor.getValue();
        assertEquals("Message should match", expectedMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance", expectedThrowable, capturedStatus.getThrowable());
        assertSame("Origin (caller) should be the context passed in", mockContext, capturedStatus.getOrigin());
    }
}
