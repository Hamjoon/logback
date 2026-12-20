package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_addWarn_21_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create a recorder and give it a simple context
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(new ContextBase());

        String warningMsg = "test warning";

        // Act: add a warning
        recorder.addWarn(warningMsg);

        // Assert: a single WARN status should have been recorded
        StatusManager statusManager = recorder.getStatusManager();
        assertNotNull("StatusManager should not be null", statusManager);

        List<Status> statusList = statusManager.getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertEquals("Status level should be WARN", Status.WARN, status.getLevel());
        assertEquals("Status message should match the warning message", warningMsg, status.getMessage());
        assertSame("The origin of the status should be the recorder itself", recorder, status.getOrigin());
    }
}
