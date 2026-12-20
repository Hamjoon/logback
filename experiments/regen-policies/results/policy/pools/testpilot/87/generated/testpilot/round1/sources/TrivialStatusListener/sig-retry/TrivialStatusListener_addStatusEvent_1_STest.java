package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TrivialStatusListener_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        TrivialStatusListener listener = new TrivialStatusListener();
        Status status1 = Mockito.mock(Status.class);
        Status status2 = Mockito.mock(Status.class);

        // Act: add two status events
        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);

        // Retrieve the internal list via the public accessor provided by TrivialStatusListener
        List<Status> storedStatuses = listener.getStatusList();

        // Assert: the list contains both statuses in the order they were added
        assertThat(storedStatuses, hasSize(2));
        assertThat(storedStatuses, contains(status1, status2));
    }
}
