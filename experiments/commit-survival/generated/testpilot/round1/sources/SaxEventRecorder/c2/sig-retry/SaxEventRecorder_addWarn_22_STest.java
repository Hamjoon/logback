package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addWarn_22_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create a context with its default status manager and a recorder bound to it
        ContextBase context = new ContextBase();               // uses a default StatusManager internally
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // No explicit setName method is required for the test – the recorder works without it.

        String warningMessage = "test warning message";
        RuntimeException cause = new RuntimeException("test cause");

        // Act: invoke the method under test
        recorder.addWarn(warningMessage, cause);

        // Assert: the context's status manager should contain exactly one WarnStatus with the
        // supplied message and throwable.
        StatusManager statusManager = context.getStatusManager();
        List<Status> statusList = statusManager.getCopyOfStatusList();

        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status recordedStatus = statusList.get(0);
        assertTrue("Recorded status should be a WarnStatus", recordedStatus instanceof WarnStatus);
        assertEquals("Message should match the one supplied to addWarn",
                warningMessage, recordedStatus.getMessage());
        assertSame("Throwable should be the same instance supplied to addWarn",
                cause, recordedStatus.getThrowable());
    }
}
