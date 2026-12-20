package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class BasicStatusManager_getCopyOfStatusListenerList_8_STest {

    @Test
    public void testGetCopyOfStatusListenerList() {
        // Arrange: create a manager and register a listener
        BasicStatusManager manager = new BasicStatusManager();
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        manager.add(listener);

        // Act: obtain a copy of the internal listener list
        List<StatusListener> copy1 = manager.getCopyOfStatusListenerList();

        // Assert: the copy reflects the added listener
        assertEquals("Copy should contain exactly one listener", 1, copy1.size());
        assertTrue("Copy should contain the listener that was added", copy1.contains(listener));

        // Modify the returned copy and verify it does not affect the manager's internal state
        copy1.clear();
        List<StatusListener> copy2 = manager.getCopyOfStatusListenerList();
        assertEquals("Manager's internal list should remain unchanged after modifying the copy", 1, copy2.size());
        assertTrue("Manager's internal list should still contain the original listener", copy2.contains(listener));

        // Ensure that each call returns a distinct list instance (i.e., a true copy)
        assertNotSame("Each call should return a new list instance", copy1, copy2);
    }
}
