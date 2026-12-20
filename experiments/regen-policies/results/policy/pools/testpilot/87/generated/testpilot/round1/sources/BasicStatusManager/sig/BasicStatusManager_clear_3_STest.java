package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link BasicStatusManager#clear()}.
 */
public class BasicStatusManager_clear_3_STest {

    @Test
    public void testClear() {
        // Arrange: create manager, add a listener and a status
        BasicStatusManager manager = new BasicStatusManager();

        // add a mock listener
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        manager.add(mockListener);
        assertEquals("Listener should be registered", 1, manager.getCopyOfStatusListenerList().size());

        // add a status
        Status status = new InfoStatus("test message", this);
        manager.add(status);
        assertEquals("Status should be registered", 1, manager.getCopyOfStatusList().size());

        // Act: clear the manager
        manager.clear();

        // Assert: status list is empty, listener list is unchanged
        assertTrue("Status list should be empty after clear", manager.getCopyOfStatusList().isEmpty());
        assertEquals("Listener list should remain unchanged after clear", 1,
                manager.getCopyOfStatusListenerList().size());

        // Also verify that a new status can be added after clear
        Status newStatus = new InfoStatus("new message", this);
        manager.add(newStatus);
        assertEquals("New status should be added after clear", 1, manager.getCopyOfStatusList().size());
    }
}
