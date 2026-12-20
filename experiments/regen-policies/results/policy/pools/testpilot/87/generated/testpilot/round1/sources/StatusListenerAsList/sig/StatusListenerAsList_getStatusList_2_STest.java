package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusListenerAsList#getStatusList()}.
 */
public class StatusListenerAsList_getStatusList_2_STest {

    @Test
    public void testGetStatusList() {
        // Arrange: create the listener and a sample status
        StatusListenerAsList listener = new StatusListenerAsList();
        Status sampleStatus = new InfoStatus("test message", this);

        // Act: add the status to the listener and retrieve the list
        listener.addStatusEvent(sampleStatus);
        List<Status> statusList = listener.getStatusList();

        // Assert: the list is not null, contains exactly one element, and that element is the one added
        assertNotNull("Status list should not be null", statusList);
        assertThat("Status list should contain exactly one element", statusList, Matchers.hasSize(1));
        assertSame("The status in the list should be the same instance that was added",
                sampleStatus, statusList.get(0));
    }
}
