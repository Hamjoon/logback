package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create a recorder with a fresh context
        Context context = new ContextBase();
        // SaxEventRecorder does not have a no‑arg constructor; use the one that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        String msg = "info message";
        RuntimeException ex = new RuntimeException("boom");

        // Act: invoke the method under test
        recorder.addInfo(msg, ex);

        // Assert: a single INFO status should have been recorded with the correct message and throwable
        // The StatusManager lives in the Context, not directly on SaxEventRecorder
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertEquals("Status level should be INFO", Status.INFO, status.getLevel());
        assertEquals("Message should match the one supplied", msg, status.getMessage());
        assertSame("Throwable should be the same instance supplied", ex, status.getThrowable());
    }
}
