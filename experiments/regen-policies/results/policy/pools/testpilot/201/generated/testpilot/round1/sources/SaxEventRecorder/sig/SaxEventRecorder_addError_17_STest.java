package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addError_17_STest {

    @Test
    public void testAddError() {
        // Arrange: create a recorder and attach a context so that statuses are stored
        SaxEventRecorder recorder = new SaxEventRecorder();
        ContextBase context = new ContextBase();
        recorder.setContext(context);

        // Act: add an error message
        String errorMessage = "boom! something went wrong";
        recorder.addError(errorMessage);

        // Assert: the context's status manager should contain exactly one ErrorStatus with the given message
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("Recorded status should be an ErrorStatus", status instanceof ErrorStatus);
        assertEquals("Error message should match the one supplied", errorMessage, status.getMessage());
        assertSame("Origin of the status should be the recorder", recorder, status.getOrigin());
    }
}
