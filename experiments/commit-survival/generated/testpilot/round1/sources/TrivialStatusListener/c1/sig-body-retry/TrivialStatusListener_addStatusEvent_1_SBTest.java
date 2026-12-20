package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class TrivialStatusListener_addStatusEvent_1_SBTest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        TrivialStatusListener listener = new TrivialStatusListener();
        Status mockStatus = Mockito.mock(Status.class);

        // Act & Assert: when the listener is NOT started, addStatusEvent should be a no‑op
        listener.addStatusEvent(mockStatus);
        assertTrue("Status list should be empty when listener is not started",
                listener.getStatusListCopy().isEmpty());

        // Start the listener
        ((LifeCycle) listener).start();
        assertTrue("Listener should report as started after start()", listener.isStarted());

        // Act: add a status event now that the listener is started
        listener.addStatusEvent(mockStatus);

        // Assert: the status should be recorded
        assertEquals("Status list should contain exactly one element after adding", 1,
                listener.getStatusListCopy().size());
        assertSame("The stored status should be the same instance that was added",
                mockStatus, listener.getStatusListCopy().get(0));
    }
}
