package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import static org.mockito.Mockito.*;

public class StatusListenerAsList_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        StatusListenerAsList listener = new StatusListenerAsList();
        Status mockStatus = mock(Status.class);

        // Act: add the mock status to the listener
        listener.addStatusEvent(mockStatus);

        // Assert: the internal list should contain exactly the added status
        List<Status> statusList = listener.getStatusList();
        assertEquals("Status list size should be 1 after adding a status", 1, statusList.size());
        assertSame("The status stored in the list should be the same instance that was added",
                mockStatus, statusList.get(0));
    }
}
