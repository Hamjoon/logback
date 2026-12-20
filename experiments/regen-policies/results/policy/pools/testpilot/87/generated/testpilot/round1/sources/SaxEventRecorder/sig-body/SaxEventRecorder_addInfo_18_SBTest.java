package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_18_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the recorder and inject the mocked context
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(mockContext);

        // Act: call addInfo
        String testMessage = "test info message";
        recorder.addInfo(testMessage);

        // Assert: a Status with the same message and INFO level was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertEquals(testMessage, capturedStatus.getMessage());
        assertEquals(Status.INFO, capturedStatus.getLevel());
    }
}
