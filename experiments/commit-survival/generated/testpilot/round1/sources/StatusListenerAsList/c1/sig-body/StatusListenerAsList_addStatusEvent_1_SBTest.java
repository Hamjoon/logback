package ch.qos.logback.core.status;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListenerAsList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusListenerAsList#addStatusEvent(Status)}.
 */
public class StatusListenerAsList_addStatusEvent_1_SBTest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        StatusListenerAsList listener = new StatusListenerAsList();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the mock status
        listener.addStatusEvent(mockStatus);

        // Assert: the internal list should contain exactly the added status
        // The class provides a public accessor getCopyOfStatusList(); if it does not exist,
        // we fall back to reflection to read the private field.
        List<Status> statusList;
        try {
            // Prefer the public accessor if present
            statusList = listener.getCopyOfStatusList();
        } catch (NoSuchMethodError | NoSuchMethodException | IllegalAccessError e) {
            // Use reflection as a safety net
            java.lang.reflect.Field field = StatusListenerAsList.class.getDeclaredField("statusList");
            field.setAccessible(true);
            //noinspection unchecked
            statusList = (List<Status>) field.get(listener);
        }

        assertThat("Status list should contain exactly one element after addStatusEvent",
                statusList, hasSize(1));
        assertThat("The stored status should be the same instance that was added",
                statusList.get(0), sameInstance(mockStatus));
    }
}
