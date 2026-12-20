package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addWarn_21_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create a Context and a recorder that is constructed with that Context
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // In case the recorder does not automatically set the context (some implementations do),
        // we set it explicitly to be safe.
        recorder.setContext(context);

        // Act: add a warning
        String warningMessage = "test warning";
        recorder.addWarn(warningMessage);

        // Assert: the warning status has been recorded
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("The status should be a WarnStatus", status instanceof WarnStatus);
        assertEquals("The warning message should match", warningMessage, status.getMessage());
        assertSame("The origin of the status should be the recorder", recorder, status.getOrigin());
    }
}
