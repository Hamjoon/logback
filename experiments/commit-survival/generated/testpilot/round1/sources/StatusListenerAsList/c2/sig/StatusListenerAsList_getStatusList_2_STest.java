package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link StatusListenerAsList#getStatusList()}.
 */
public class StatusListenerAsList_getStatusList_2_STest {

    @Test
    public void testGetStatusList() {
        // Create the listener under test
        StatusListenerAsList listener = new StatusListenerAsList();

        // The list should be empty initially
        assertTrue("Initial status list should be empty", listener.getStatusList().isEmpty());

        // Create a mock Status instance and add it to the listener
        Status mockStatus = Mockito.mock(Status.class);
        listener.addStatusEvent(mockStatus);

        // Retrieve the list and verify it contains the added status
        List<Status> statusList = listener.getStatusList();
        assertEquals("Status list should contain exactly one element after addition", 1, statusList.size());
        assertSame("The stored status should be the same instance that was added", mockStatus, statusList.get(0));

        // Verify that subsequent calls return the same list instance (no copy is made)
        List<Status> secondRetrieval = listener.getStatusList();
        assertSame("Subsequent calls to getStatusList should return the same list instance", statusList, secondRetrieval);
    }
}
