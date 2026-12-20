package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusListenerAsList_getStatusList_2_STest {

    @Test
    public void testGetStatusList() {
        // Arrange: create the listener and a couple of concrete Status objects
        StatusListenerAsList listener = new StatusListenerAsList();

        Status status1 = new StatusBase(Status.INFO, "first message", this);
        Status status2 = new StatusBase(Status.WARN, "second message", this);

        // Act: add the statuses via the listener interface
        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);

        // Retrieve the internal list
        java.util.List<Status> statusList = listener.getStatusList();

        // Assert: the list contains exactly the two statuses in insertion order
        assertThat("Status list should have size 2", statusList, hasSize(2));
        assertThat("First element should be status1", statusList.get(0), sameInstance(status1));
        assertThat("Second element should be status2", statusList.get(1), sameInstance(status2));

        // Additionally verify that the list returned is the same instance used internally
        // (modifying it should affect the listener's view)
        Status extra = new StatusBase(Status.ERROR, "extra", this);
        statusList.add(extra);
        assertThat(listener.getStatusList(), hasItem(sameInstance(extra)));
    }
}
