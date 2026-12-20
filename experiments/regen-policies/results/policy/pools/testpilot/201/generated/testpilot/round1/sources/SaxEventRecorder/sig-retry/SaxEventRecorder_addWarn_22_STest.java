package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManagerImpl;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Test for {@link SaxEventRecorder#addWarn(String)}.
 */
public class SaxEventRecorder_addWarn_22_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create a real context with a StatusManagerImpl so we can inspect added statuses
        ContextBase context = new ContextBase();
        StatusManagerImpl statusManager = new StatusManagerImpl();
        context.setStatusManager(statusManager);

        // SaxEventRecorder requires a Context in its constructor
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Act: invoke the method under test
        String warningMessage = "This is a test warning";
        recorder.addWarn(warningMessage);

        // Assert: a single WarnStatus with the expected message should have been added
        List<Status> statusList = statusManager.getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("Recorded status should be a WarnStatus", status instanceof WarnStatus);
        assertEquals("Warning message should match", warningMessage, status.getMessage());
    }
}
