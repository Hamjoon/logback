package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class StatusListenerAsList_getStatusList_2_SBTest {

    @Test
    public void testGetStatusList() {
        // Arrange: create the listener and a mock Status
        StatusListenerAsList listener = new StatusListenerAsList();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the mock status to the listener
        listener.addStatusEvent(mockStatus);
        List<Status> statusList = listener.getStatusList();

        // Assert: the list is not null and contains exactly the added status
        assertNotNull("Status list should not be null", statusList);
        assertEquals("Status list should contain one element", 1, statusList.size());
        assertSame("The element in the list should be the mock status added", mockStatus, statusList.get(0));

        // Additional sanity check: successive calls return the same list instance
        List<Status> secondCall = listener.getStatusList();
        assertSame("Subsequent calls should return the same list instance", statusList, secondCall);
    }
}
