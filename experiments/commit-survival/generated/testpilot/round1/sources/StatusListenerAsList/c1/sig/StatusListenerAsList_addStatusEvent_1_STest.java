package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StatusListenerAsList_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        StatusListenerAsList listener = new StatusListenerAsList();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the mock status to the listener
        listener.addStatusEvent(mockStatus);

        // Assert: the internal list should contain exactly the added status
        assertEquals("Status list size should be 1 after adding a status", 1, listener.getStatusList().size());
        assertSame("The stored status should be the same instance that was added",
                mockStatus, listener.getStatusList().get(0));
    }
}
