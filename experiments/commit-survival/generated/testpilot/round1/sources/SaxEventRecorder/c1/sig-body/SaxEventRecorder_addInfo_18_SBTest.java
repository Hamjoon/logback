package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_18_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create a recorder and attach a real ContextBase
        SaxEventRecorder recorder = new SaxEventRecorder();
        ContextBase context = new ContextBase();
        recorder.setContext(context);

        // Act: invoke addInfo with a test message
        String testMessage = "test info message";
        recorder.addInfo(testMessage);

        // Assert: the context's StatusManager should contain exactly one InfoStatus
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("Recorded status should be an InfoStatus", status instanceof InfoStatus);
        assertEquals("Message of the InfoStatus should match the supplied text", testMessage, status.getMessage());
        assertSame("Origin of the status should be the recorder instance", recorder, status.getOrigin());
    }
}
