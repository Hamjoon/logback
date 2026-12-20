package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addError_18_STest {

    @Test
    public void testAddError() throws Exception {
        // Arrange: create recorder with a mock Context and a mock ElementPath (required constructor)
        Context mockContext = Mockito.mock(Context.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // Act: add an error with a specific message and throwable
        String errorMessage = "test error message";
        IllegalArgumentException cause = new IllegalArgumentException("illegal argument");
        recorder.addError(errorMessage, cause);

        // Use reflection to obtain the private statusList field
        Field statusListField = SaxEventRecorder.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) statusListField.get(recorder);

        // Assert: exactly one status entry was recorded
        assertNotNull("statusList should not be null", statusList);
        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status recordedStatus = statusList.get(0);
        // It must be an ErrorStatus
        assertTrue("Recorded status should be an instance of ErrorStatus",
                recordedStatus instanceof ErrorStatus);

        // Verify message and throwable are the ones we supplied
        assertEquals("Error message should match", errorMessage, recordedStatus.getMessage());
        assertSame("Throwable should be the same instance supplied", cause, recordedStatus.getThrowable());
    }
}
