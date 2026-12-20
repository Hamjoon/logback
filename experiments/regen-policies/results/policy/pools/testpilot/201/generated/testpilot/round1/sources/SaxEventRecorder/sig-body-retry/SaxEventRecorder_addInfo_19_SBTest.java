package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create a real context (it provides a real StatusManager)
        ContextBase context = new ContextBase();

        // Act: create the recorder with the context and add an INFO message
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        String testMessage = "test info message";
        recorder.addInfo(testMessage);

        // Assert: the status manager should contain exactly one INFO status with the given message
        StatusManager statusManager = context.getStatusManager();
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
