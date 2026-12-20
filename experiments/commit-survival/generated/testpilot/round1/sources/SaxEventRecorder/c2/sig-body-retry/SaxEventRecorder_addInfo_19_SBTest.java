package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create a context that records statuses
        ContextBase context = new ContextBase();

        // SaxEventRecorder requires a Context in its constructor
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // The recorder already knows its context, but calling setContext again is harmless
        recorder.setContext(context);

        // Act: invoke the method under test
        RuntimeException cause = new RuntimeException("boom");
        String msg = "test info message";
        recorder.addInfo(msg, cause);

        // Assert: the context's status manager should contain a single InfoStatus
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("Recorded status should be an InfoStatus", status instanceof InfoStatus);
        assertEquals("Message should match the one supplied to addInfo", msg, status.getMessage());
        assertSame("Throwable should be the same instance supplied to addInfo", cause, status.getThrowable());
    }
}
