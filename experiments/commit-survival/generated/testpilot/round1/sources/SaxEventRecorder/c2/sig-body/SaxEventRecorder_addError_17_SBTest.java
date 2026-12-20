package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addError_17_SBTest {

    @Test
    public void testAddError() {
        // Arrange: create a real Context so we can inspect the StatusManager
        Context context = new ContextBase();

        // SaxEventRecorder has a no‑arg constructor; we must set the context explicitly
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(context);

        // Act: invoke the method under test
        String errorMessage = "test error message";
        RuntimeException cause = new RuntimeException("boom");
        recorder.addError(errorMessage, cause);

        // Assert: the error should have been recorded in the context's StatusManager
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();

        // There should be exactly one status entry (the error we just added)
        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status recorded = statusList.get(0);
        assertEquals("The recorded status must be at ERROR level",
                Status.ERROR, recorded.getLevel());
        assertTrue("The recorded message must contain the supplied text",
                recorded.getMessage().contains(errorMessage));
        assertSame("The recorded throwable must be the same instance passed to addError",
                cause, recorded.getThrowable());
    }
}
