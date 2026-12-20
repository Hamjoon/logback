package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addError_16_STest {

    @Test
    public void testAddError() throws Exception {
        // Arrange: create a recorder with a context (required for ContextAwareBase)
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // Act: add an error message
        String errorMessage = "boom!";
        recorder.addError(errorMessage);

        // Assert: the recorder should have stored exactly one Status of type ErrorStatus
        // The status list is a protected field in ContextAwareBase, so we access it via reflection.
        Field statusListField = ContextAwareBase.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) statusListField.get(recorder);

        assertNotNull("status list should not be null", statusList);
        assertEquals("exactly one status should have been recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("recorded status should be an ErrorStatus", status instanceof ErrorStatus);
        assertEquals("error message should match", errorMessage, status.getMessage());
        assertSame("origin of the status should be the recorder itself", recorder, status.getOrigin());
    }
}
