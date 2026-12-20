package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.SimpleStatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addWarn_22_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create a recorder and wire it with a mock Context that returns a real StatusManager
        SaxEventRecorder recorder = new SaxEventRecorder();

        Context mockContext = Mockito.mock(Context.class);
        SimpleStatusManager statusManager = new SimpleStatusManager();
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);

        recorder.setContext(mockContext);

        // Act: invoke the method under test
        String warningMessage = "test warning";
        recorder.addWarn(warningMessage);

        // Assert: a WarnStatus with the correct message should have been added to the status manager
        List<Status> statusList = statusManager.getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status recordedStatus = statusList.get(0);
        assertTrue("Recorded status should be a WarnStatus", recordedStatus instanceof WarnStatus);
        assertEquals("Message of the recorded status should match", warningMessage, recordedStatus.getMessage());
        assertEquals("Status level should be WARN", Status.WARN, recordedStatus.getLevel());
    }
}
