package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link StatusListenerAsList#getStatusList()}.
 */
public class StatusListenerAsList_getStatusList_2_SBTest {

    @Test
    public void testGetStatusList() {
        // Arrange: create the listener and a mock Status
        StatusListenerAsList listener = new StatusListenerAsList();
        Status mockStatus1 = Mockito.mock(Status.class);
        Status mockStatus2 = Mockito.mock(Status.class);

        // Act: add two status events
        listener.addStatusEvent(mockStatus1);
        listener.addStatusEvent(mockStatus2);

        // Retrieve the list twice to verify it is the same instance
        List<Status> firstRetrieval = listener.getStatusList();
        List<Status> secondRetrieval = listener.getStatusList();

        // Assert: the list contains exactly the two added statuses in order
        assertThat(firstRetrieval, Matchers.contains(mockStatus1, mockStatus2));

        // Assert: both retrievals refer to the same list instance (no defensive copy)
        assertSame("getStatusList should return the same mutable list instance",
                firstRetrieval, secondRetrieval);

        // Further assert that the list is mutable – adding directly to the returned list
        // should be reflected in subsequent calls.
        Status mockStatus3 = Mockito.mock(Status.class);
        firstRetrieval.add(mockStatus3);
        List<Status> afterDirectAdd = listener.getStatusList();
        assertThat(afterDirectAdd, Matchers.contains(mockStatus1, mockStatus2, mockStatus3));
    }
}
