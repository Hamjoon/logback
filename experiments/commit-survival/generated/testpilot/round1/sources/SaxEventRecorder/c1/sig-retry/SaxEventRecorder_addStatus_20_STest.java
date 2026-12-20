package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addStatus_20_STest {

    @Test
    public void testAddStatus() throws Exception {
        // Arrange: create a recorder with a mock Context (the only required constructor argument)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Verify the internal status list is initially empty
        Field statusListField = SaxEventRecorder.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) statusListField.get(recorder);
        assertTrue("Status list should start empty", statusList.isEmpty());

        // Create a mock Status
        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.getMessage()).thenReturn("test status");

        // Act: add the status
        recorder.addStatus(mockStatus);

        // Assert: the internal list now contains the status
        assertEquals("Status list should contain exactly one element after addStatus", 1, statusList.size());
        assertSame("The stored status should be the same instance that was added", mockStatus, statusList.get(0));

        // No exception means the status was also forwarded to the ContextAwareBase implementation.
        // (Context does not expose addStatus directly, so we only verify that the call succeeded.)
    }
}
