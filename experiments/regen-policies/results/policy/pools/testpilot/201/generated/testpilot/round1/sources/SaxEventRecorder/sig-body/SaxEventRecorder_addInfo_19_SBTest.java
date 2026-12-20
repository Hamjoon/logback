package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create recorder and inject a mock context (required for ContextAwareBase)
        SaxEventRecorder recorder = new SaxEventRecorder();
        Context mockContext = Mockito.mock(Context.class);
        recorder.setContext(mockContext);

        // Act: add an info message
        String testMessage = "test info message";
        recorder.addInfo(testMessage);

        // Assert: the status manager should contain exactly one INFO status with the given message
        StatusManager statusManager = recorder.getStatusManager();
        assertNotNull("StatusManager should not be null", statusManager);

        List<Status> statusList = statusManager.getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status recordedStatus = statusList.get(0);
        assertEquals("Recorded status should be INFO level",
                Status.INFO, recordedStatus.getLevel());
        assertEquals("Recorded status message should match the input",
                testMessage, recordedStatus.getMessage());
    }
}
