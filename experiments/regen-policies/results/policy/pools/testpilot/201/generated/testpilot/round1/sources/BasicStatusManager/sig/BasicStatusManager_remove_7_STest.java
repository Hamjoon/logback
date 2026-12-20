package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#remove(StatusListener)}.
 */
public class BasicStatusManager_remove_7_STest {

    @Test
    public void testRemove() {
        // Arrange: create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);

        // Pre‑condition: the listener list should be empty
        List<StatusListener> beforeAdd = manager.getCopyOfStatusListenerList();
        assertTrue("Listener list should start empty", beforeAdd.isEmpty());

        // Act: add the listener and verify it is present
        manager.add(listener);
        List<StatusListener> afterAdd = manager.getCopyOfStatusListenerList();
        assertEquals("Listener list should contain exactly one element after add", 1, afterAdd.size());
        assertSame("The added listener should be the same instance", listener, afterAdd.get(0));

        // Act: remove the listener
        manager.remove(listener);
        List<StatusListener> afterRemove = manager.getCopyOfStatusListenerList();

        // Assert: the listener list should be empty again
        assertTrue("Listener list should be empty after removal", afterRemove.isEmpty());
    }
}
