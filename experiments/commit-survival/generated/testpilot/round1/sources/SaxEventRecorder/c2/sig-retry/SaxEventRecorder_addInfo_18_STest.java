package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_addInfo_18_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create mocks for Context, StatusManager and ElementPath
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        ElementPath mockElementPath = mock(ElementPath.class); // required constructor argument

        // Create the recorder using the constructor that accepts Context and ElementPath
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // Act: invoke addInfo with a test message
        String testMessage = "test info message";
        recorder.addInfo(testMessage);

        // Assert: verify that a Status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message stored in InfoStatus should match the input", testMessage, capturedStatus.getMessage());
    }
}
