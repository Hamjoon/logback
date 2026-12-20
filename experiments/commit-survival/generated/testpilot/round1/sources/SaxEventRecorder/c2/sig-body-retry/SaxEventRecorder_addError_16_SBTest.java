package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addError_16_SBTest {

    @Test
    public void testAddError() {
        // Arrange: create a context and a recorder bound to that context
        Context context = new ContextBase();
        // SaxEventRecorder does not have a no‑arg constructor; use the constructor that accepts a Context.
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        String errorMessage = "boom";

        // Act: invoke the method under test
        recorder.addError(errorMessage);

        // Assert: the context's status manager should contain exactly one error status with the given message
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statuses.size());

        Status status = statuses.get(0);
        assertEquals("The recorded status should be an error", Status.ERROR, status.getLevel());
        assertEquals("The error message should match the one supplied", errorMessage, status.getMessage());
    }
}
