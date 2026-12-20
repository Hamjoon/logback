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

        // Use reflection to obtain the internal list that stores the statuses
        Field listField = TrivialStatusListener.class.getDeclaredField("list");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) listField.get(listener);

        // Pre‑condition: listener is not started, list should be empty
        assertTrue("Listener should not be started initially", !((LifeCycle) listener).isStarted());
        assertEquals("List must be empty before start", 0, statusList.size());

        // Act: call addStatusEvent while not started
        listener.addStatusEvent(mockStatus);

        // Assert: list is still empty because listener is not started
        assertEquals("List must remain empty when listener is not started", 0, statusList.size());

        // Start the listener
        ((LifeCycle) listener).start();
        assertTrue("Listener should be started after start()", ((LifeCycle) listener).isStarted());

        // Act: add a status now that the listener is started
        listener.addStatusEvent(mockStatus);

        // Assert: the status is stored
        assertEquals("List must contain exactly one status after add", 1, statusList.size());
        assertSame("Stored status must be the same instance that was added", mockStatus, statusList.get(0));

        // Stop the listener
        ((LifeCycle) listener).stop();
        assertTrue("Listener should be stopped after stop()", !((LifeCycle) listener).isStarted());

        // Act: attempt to add another status after stop
        listener.addStatusEvent(mockStatus);

        // Assert: list size must remain unchanged
        assertEquals("List size must not change after listener is stopped", 1, statusList.size());
    }
}
