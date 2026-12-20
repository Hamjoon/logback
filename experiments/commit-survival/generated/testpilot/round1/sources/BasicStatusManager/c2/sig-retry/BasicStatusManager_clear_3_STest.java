package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link BasicStatusManager#clear()}.
 */
public class BasicStatusManager_clear_3_STest {

    @Test
    public void testClear() {
        // Create the manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // Add a status and verify it is stored
        manager.add(new InfoStatus("first", manager));
        assertEquals("Status list should contain one element before clear()", 1,
                manager.getCopyOfStatusList().size());

        // Clear the manager
        manager.clear();

        // After clear the status list must be empty
        assertTrue("Status list should be empty after clear()", manager.getCopyOfStatusList().isEmpty());

        // Reset mock interactions so we only count events after the clear
        Mockito.reset(listener);

        // Add another status after clear and verify the listener is still active
        manager.add(new InfoStatus("second", manager));

        // The listener should have received exactly one status event (the one added after clear)
        Mockito.verify(listener, Mockito.times(1)).addStatusEvent(Mockito.any(Status.class));
    }
}
