package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addStatus_20_STest {

    @Test
    public void testAddStatus() throws Exception {
        // Arrange: create a recorder with a simple context
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // Create a concrete Status instance (use ErrorStatus, a concrete subclass of Status)
        // Pass null as the origin; SaxEventRecorder.addStatus should set the origin to the recorder.
        Status status = new ErrorStatus("test message", null);

        // Act: add the status to the recorder
        recorder.addStatus(status);

        // Assert 1: the status should be stored in the recorder's internal status list
        // The field is declared in ContextAwareBase, the superclass of SaxEventRecorder
        Field statusListField = recorder.getClass().getSuperclass().getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) statusListField.get(recorder);
        assertNotNull("Internal status list should not be null", statusList);
        assertEquals("Internal status list should contain exactly one element", 1, statusList.size());
        assertSame("The stored status should be the same instance that was added", status, statusList.get(0));

        // Assert 2: the origin of the status should be set to the recorder (ContextAwareImpl behavior)
        assertSame("Status origin should be set to the recorder", recorder, status.getOrigin());
    }
}
