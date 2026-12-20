package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link StatusListenerAsList#addStatusEvent(Status)}.
 */
public class StatusListenerAsList_addStatusEvent_1_SBTest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status instance
        StatusListenerAsList listener = new StatusListenerAsList();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the status event
        listener.addStatusEvent(mockStatus);

        // Assert: the internal list should contain exactly the added status.
        // The public API of StatusListenerAsList provides getStatusList()
        // which returns a copy of the internal list.
        List<Status> statusList = listener.getStatusList();
        assertEquals("Status list should contain exactly one element after add", 1, statusList.size());
        assertSame("The stored status should be the same instance that was added",
                mockStatus, statusList.get(0));
    }
}
