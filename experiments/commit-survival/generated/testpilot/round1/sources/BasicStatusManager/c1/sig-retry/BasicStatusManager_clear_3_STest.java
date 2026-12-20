package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BasicStatusManager_clear_3_STest {

    @Test
    public void testClear() {
        // Create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // Add a couple of statuses
        manager.add(new InfoStatus("first status", this));
        manager.add(new InfoStatus("second status", this));

        // Verify that statuses and listener are registered
        assertEquals("Pre‑clear: expected 2 statuses", 2, manager.getCopyOfStatusList().size());
        assertEquals("Pre‑clear: expected 1 listener", 1,
                manager.getCopyOfStatusListenerList().size());

        // Clear the manager
        manager.clear();

        // After clear, the status list must be empty but listeners must remain
        assertTrue("Post‑clear: status list should be empty", manager.getCopyOfStatusList().isEmpty());
        assertEquals("Post‑clear: listener list should still contain the mock", 1,
                manager.getCopyOfStatusListenerList().size());

        // Adding a new status after clear should still notify the listener
        manager.add(new InfoStatus("third status", this));
        Mockito.verify(listener).addStatusEvent(Mockito.any(Status.class));
    }
}
