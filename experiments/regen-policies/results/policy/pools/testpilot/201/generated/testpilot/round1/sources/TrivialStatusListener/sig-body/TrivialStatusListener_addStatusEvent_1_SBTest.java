package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TrivialStatusListener#addStatusEvent(Status)}.
 */
public class TrivialStatusListener_addStatusEvent_1_SBTest {

    @Test
    public void testAddStatusEvent() {
        // Arrange
        TrivialStatusListener listener = new TrivialStatusListener();
        Status mockStatus = Mockito.mock(Status.class);

        // Act & Assert – listener not started, status must NOT be recorded
        listener.addStatusEvent(mockStatus);
        assertTrue("Status list should be empty when listener is not started",
                listener.getStatusList().isEmpty());

        // Start the listener
        listener.start();
        assertTrue("Listener should report as started after start()", listener.isStarted());

        // Act – add a status now that the listener is started
        listener.addStatusEvent(mockStatus);

        // Assert – the status should be recorded
        assertEquals("Status list should contain exactly one element after adding", 1,
                listener.getStatusList().size());
        assertSame("The recorded status should be the same instance that was added",
                mockStatus, listener.getStatusList().get(0));
    }
}
