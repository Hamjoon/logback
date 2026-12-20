package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a recorder with a concrete Context to avoid NPEs inside ContextAwareImpl
        SaxEventRecorder recorder = new SaxEventRecorder();
        Context context = new ContextBase();
        recorder.setContext(context);

        // Act: add an INFO status with a non‑null throwable
        String firstMessage = "first info message";
        RuntimeException firstException = new RuntimeException("first exception");
        recorder.addInfo(firstMessage, firstException);

        // Act: add an INFO status with a null throwable
        String secondMessage = "second info message";
        recorder.addInfo(secondMessage, null);

        // Assert: verify that two Status objects have been recorded
        List<Status> statusList = recorder.getStatusList();
        assertEquals("Two status entries should have been recorded", 2, statusList.size());

        // First entry checks
        Status firstStatus = statusList.get(0);
        assertTrue("First status should be an InfoStatus", firstStatus instanceof InfoStatus);
        assertEquals("Message of first status should match", firstMessage, firstStatus.getMessage());
        assertSame("Throwable of first status should be the one supplied", firstException, firstStatus.getThrowable());

        // Second entry checks
        Status secondStatus = statusList.get(1);
        assertTrue("Second status should be an InfoStatus", secondStatus instanceof InfoStatus);
        assertEquals("Message of second status should match", secondMessage, secondStatus.getMessage());
        assertNull("Throwable of second status should be null", secondStatus.getThrowable());
    }
}
