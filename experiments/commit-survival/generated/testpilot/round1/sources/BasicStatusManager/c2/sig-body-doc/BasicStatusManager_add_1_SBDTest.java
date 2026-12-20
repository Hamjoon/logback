package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class BasicStatusManager_add_1_SBDTest {

    @Test
    public void testAdd() {
        // Create the manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // Create a mock Status with WARN level
        Status status = Mockito.mock(Status.class);
        Mockito.when(status.getLevel()).thenReturn(Status.WARN);

        // Add the status
        manager.add(status);

        // Verify that the listener was notified (fireStatusAddEvent)
        Mockito.verify(listener).addStatusEvent(status);

        // Verify count incremented
        assertEquals("Count should be 1 after a single add", 1, manager.getCount());

        // Verify that the manager's level was updated to WARN
        assertEquals("Level should be updated to WARN", Status.WARN, manager.getLevel());

        // Verify that the status is stored in the header list
        assertEquals("Header list should contain the added status", 1, manager.getCopyOfStatusList().size());
        assertSame("Stored status should be the same instance that was added",
                status, manager.getCopyOfStatusList().get(0));
    }
}
