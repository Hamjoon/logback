package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusListenerAsList#addStatusEvent(Status)}.
 */
public class StatusListenerAsList_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status instance
        StatusListenerAsList listener = new StatusListenerAsList();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the mock status to the listener
        listener.addStatusEvent(mockStatus);

        // Assert: the internal list should contain exactly the added status
        assertEquals("Status list size should be 1 after adding a status", 1, listener.getStatusList().size());
        assertThat("Status list should contain the added status in order",
                listener.getStatusList(),
                Matchers.contains(mockStatus));
    }
}
