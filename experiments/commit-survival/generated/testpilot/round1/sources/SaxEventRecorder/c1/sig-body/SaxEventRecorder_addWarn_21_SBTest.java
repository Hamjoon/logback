package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_addWarn_21_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(mockContext);

        // Act: invoke the method under test
        String warningMessage = "test warning";
        recorder.addWarn(warningMessage);

        // Assert: a Warn Status with the correct message was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertEquals(warningMessage, capturedStatus.getMessage());
        assertEquals(Status.WARN, capturedStatus.getLevel());
    }
}
