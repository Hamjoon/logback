package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

/**
 * Tests for {@link StatusListenerAsList#getStatusList()}.
 */
public class StatusListenerAsList_getStatusList_2_STest {

    @Test
    public void testGetStatusList() {
        // Arrange: create the listener and a couple of Status objects.
        StatusListenerAsList listener = new StatusListenerAsList();
        Status info = new InfoStatus("info message", this);
        Status error = new ErrorStatus("error message", this);

        // Act: add the statuses via the listener API.
        listener.addStatusEvent(info);
        listener.addStatusEvent(error);
        List<Status> statusList = listener.getStatusList();

        // Assert: the returned list contains the statuses in insertion order.
        assertThat("Status list should contain the added statuses in order",
                statusList, contains(info, error));

        // Additional sanity checks.
        assertEquals("List size should be 2", 2, statusList.size());
        assertSame("First element should be the info status", info, statusList.get(0));
        assertSame("Second element should be the error status", error, statusList.get(1));
    }
}
