package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventRecorder_addWarn_23_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create mocks for Context, its StatusManager and ElementPath
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the recorder using the constructor that accepts Context and ElementPath
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // Act: invoke addWarn with a message and an exception
        String warningMessage = "test warning";
        RuntimeException exception = new RuntimeException("boom");
        recorder.addWarn(warningMessage, exception);

        // Assert: verify that a Warn Status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("Status should not be null", capturedStatus);
        assertEquals("Status level should be WARN", Status.WARN, capturedStatus.getLevel());
        assertEquals("Message should match", warningMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance", exception, capturedStatus.getThrowable());
    }
}
