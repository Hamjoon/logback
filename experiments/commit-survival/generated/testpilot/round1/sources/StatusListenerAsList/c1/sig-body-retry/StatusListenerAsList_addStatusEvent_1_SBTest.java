package ch.qos.logback.core.status;

import org.junit.Test;
import java.util.List;
import java.lang.reflect.Field;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusListenerAsList#addStatusEvent(Status)}.
 */
public class StatusListenerAsList_addStatusEvent_1_SBTest {

    @Test
    public void testAddStatusEvent() throws Exception {
        // Arrange: create the listener and a mock Status
        StatusListenerAsList listener = new StatusListenerAsList();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the mock status
        listener.addStatusEvent(mockStatus);

        // Assert: retrieve the internal list via reflection
        Field field = StatusListenerAsList.class.getDeclaredField("statusList");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) field.get(listener);

        assertThat("Status list should contain exactly one element after addStatusEvent",
                statusList, hasSize(1));
        assertThat("The stored status should be the same instance that was added",
                statusList.get(0), sameInstance(mockStatus));
    }
}
