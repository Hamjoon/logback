package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class TrivialStatusListener_addStatusEvent_1_SBTest {

    @Test
    public void testAddStatusEvent() throws Exception {
        // Arrange
        TrivialStatusListener listener = new TrivialStatusListener();
        Status mockStatus = Mockito.mock(Status.class);

        // Use reflection to access the private 'list' field that stores added statuses
        Field listField = TrivialStatusListener.class.getDeclaredField("list");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) listField.get(listener);

        // Pre‑condition: listener is not started, list should be empty
        assertTrue("Listener should not be started initially", !((LifeCycle) listener).isStarted());
        assertTrue("Status list should be empty before start", statusList.isEmpty());

        // Act: call addStatusEvent while listener is not started
        listener.addStatusEvent(mockStatus);

        // Assert: list is still empty because listener was not started
        assertTrue("Status should not be added when listener is not started", statusList.isEmpty());

        // Start the listener
        ((LifeCycle) listener).start();
        assertTrue("Listener should be started after start()", ((LifeCycle) listener).isStarted());

        // Act: add a status now that the listener is started
        listener.addStatusEvent(mockStatus);

        // Assert: the status is stored in the internal list
        assertEquals("Exactly one status should have been added", 1, statusList.size());
        assertSame("The stored status should be the one that was added", mockStatus, statusList.get(0));
    }
}
