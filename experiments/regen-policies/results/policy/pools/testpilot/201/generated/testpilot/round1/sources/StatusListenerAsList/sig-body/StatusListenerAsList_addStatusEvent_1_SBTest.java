package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Test for {@link StatusListenerAsList#addStatusEvent(Status)}.
 */
public class StatusListenerAsList_addStatusEvent_1_SBTest {

    @Test
    public void testAddStatusEvent() throws Exception {
        // Arrange: create the listener and a mock Status instance
        StatusListenerAsList listener = new StatusListenerAsList();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the status event
        listener.addStatusEvent(mockStatus);

        // Assert: retrieve the internal list via reflection (in case the API does not expose it)
        Field listField = StatusListenerAsList.class.getDeclaredField("statusList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) listField.get(listener);

        // Verify that the list now contains exactly the mock status we added
        assertEquals("Status list should contain exactly one element", 1, statusList.size());
        assertSame("The stored status should be the same instance that was added", mockStatus, statusList.get(0));

        // Additionally, use Hamcrest for a more expressive check
        assertThat("Status list should contain the mock status", statusList, Matchers.contains(mockStatus));
    }
}
