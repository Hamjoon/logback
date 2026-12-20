package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

public class StatusListenerAsList_getStatusList_2_SBTest {

    @Test
    public void testGetStatusList() {
        // Create the listener under test
        StatusListenerAsList listener = new StatusListenerAsList();

        // Initially the list should be empty
        List<Status> initialList = listener.getStatusList();
        assertNotNull("The returned list must not be null", initialList);
        assertThat("Initial list should be empty", initialList, Matchers.hasSize(0));

        // Add a mock Status to the listener
        Status mockStatus = Mockito.mock(Status.class);
        listener.addStatusEvent(mockStatus);

        // Retrieve the list again and verify it contains the added status
        List<Status> statusList = listener.getStatusList();
        assertThat("List should contain exactly one element after adding a status", statusList, Matchers.hasSize(1));
        assertSame("The stored status should be the same instance that was added", mockStatus, statusList.get(0));
    }
}
