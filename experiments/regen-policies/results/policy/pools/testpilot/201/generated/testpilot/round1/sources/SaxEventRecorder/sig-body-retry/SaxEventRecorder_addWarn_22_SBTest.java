package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventRecorder_addWarn_22_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create a mock Context and a mock StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // SaxEventRecorder does not have a no‑arg constructor; use the constructor that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Act: invoke the method under test
        String warningMessage = "test warning";
        recorder.addWarn(warningMessage);

        // Assert: verify that a WarnStatus with the correct message was added to the status manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status recordedStatus = statusCaptor.getValue();
        assertTrue("Recorded status should be a WarnStatus", recordedStatus instanceof WarnStatus);
        assertEquals("Message of the recorded status should match", warningMessage, recordedStatus.getMessage());
        assertEquals("Status level should be WARN", Status.WARN, recordedStatus.getLevel());
    }
}
