package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_20_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create a real Context so we can inspect the generated Status objects
        ContextBase context = new ContextBase();

        // SaxEventRecorder implements ContextAware; we can set the context directly
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(context);   // method provided by ContextAwareBase

        // Act: invoke the method under test
        String testMessage = "test info message";
        RuntimeException testException = new RuntimeException("test cause");
        recorder.addInfo(testMessage, testException);

        // Assert: the context's StatusManager should contain an InfoStatus with the same
        // message and throwable we supplied.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertFalse("No status was recorded", statusList.isEmpty());

        // The most recent status should be the one we just added
        Status lastStatus = statusList.get(statusList.size() - 1);
        assertTrue("Recorded status is not an InfoStatus", lastStatus instanceof InfoStatus);
        assertEquals("Message stored in status does not match", testMessage, lastStatus.getMessage());
        assertSame("Throwable stored in status does not match", testException, lastStatus.getThrowable());
    }
}
