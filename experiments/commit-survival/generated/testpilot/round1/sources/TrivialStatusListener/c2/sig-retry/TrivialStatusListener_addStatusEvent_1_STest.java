package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class TrivialStatusListener_addStatusEvent_1_STest {

    /**
     * Retrieves the internal {@code statusList} field from a {@link TrivialStatusListener}
     * instance via reflection. This avoids a direct dependency on a public accessor
     * method (which does not exist in the current version of the class).
     *
     * @param listener the listener whose status list should be accessed
     * @return the mutable list that stores the added {@link Status} objects
     * @throws Exception if the reflective access fails
     */
    @SuppressWarnings("unchecked")
    private List<Status> getInternalStatusList(TrivialStatusListener listener) throws Exception {
        Field field = TrivialStatusListener.class.getDeclaredField("statusList");
        field.setAccessible(true);
        return (List<Status>) field.get(listener);
    }

    @Test
    public void testAddStatusEvent() throws Exception {
        // Arrange: create the listener and verify it starts empty
        TrivialStatusListener listener = new TrivialStatusListener();
        List<Status> initialList = getInternalStatusList(listener);
        assertTrue("Listener should start with an empty status list", initialList.isEmpty());

        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the mock status
        listener.addStatusEvent(mockStatus);

        // Assert: the internal list now contains exactly the added status
        List<Status> statusList = getInternalStatusList(listener);
        assertEquals("Status list should contain exactly one element after addStatusEvent", 1, statusList.size());
        assertSame("The stored status should be the same instance that was added", mockStatus, statusList.get(0));
    }
}
