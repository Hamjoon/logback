package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class StatusListenerAsList_getStatusList_2_SBTest {

    @Test
    public void testGetStatusList() {
        // Create the listener under test
        StatusListenerAsList listener = new StatusListenerAsList();

        // The list should be empty initially
        assertTrue("Initial status list should be empty", listener.getStatusList().isEmpty());

        // Prepare mock Status objects
        Status status1 = Mockito.mock(Status.class);
        Status status2 = Mockito.mock(Status.class);

        // Add the mock statuses via the listener API
        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);

        // Retrieve the list and verify its contents and order
        java.util.List<Status> statusList = listener.getStatusList();
        assertThat("Status list should contain exactly two elements", statusList, hasSize(2));
        assertThat("Elements should be in the order they were added", statusList, contains(status1, status2));

        // Verify that the returned list is mutable and reflects changes on the listener
        statusList.clear();
        assertTrue("After clearing, the listener's status list should be empty", listener.getStatusList().isEmpty());
    }
}
