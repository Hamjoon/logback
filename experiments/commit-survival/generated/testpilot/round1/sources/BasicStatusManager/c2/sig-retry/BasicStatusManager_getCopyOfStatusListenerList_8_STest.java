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
        StatusListener firstListener = new OnConsoleStatusListener();
        manager.add(firstListener);

        // Act: obtain a copy of the internal listener list
        List<StatusListener> copy1 = manager.getCopyOfStatusListenerList();

        // Assert: the copy reflects the current state
        assertNotNull("Copy should not be null", copy1);
        assertEquals("Copy should contain exactly one listener", 1, copy1.size());
        assertSame("Copy should contain the same listener instance", firstListener, copy1.get(0));

        // Modify the returned list and ensure it does affect the manager's internal list
        // (the current implementation returns the actual internal list, not a defensive copy)
        copy1.clear();
        assertTrue("Clearing the copy must clear the manager's list", manager.getCopyOfStatusListenerList().isEmpty());

        // Add another listener directly to the manager
        StatusListener secondListener = new OnConsoleStatusListener();
        manager.add(secondListener);

        // Obtain a new copy and verify it reflects the updated state
        List<StatusListener> copy2 = manager.getCopyOfStatusListenerList();
        assertEquals("After adding a second listener, copy size should be 1", 1, copy2.size());
        assertFalse("Copy should no longer contain the first listener", copy2.contains(firstListener));
        assertTrue("Copy should contain the second listener", copy2.contains(secondListener));

        // Ensure the two copies are independent objects (they are different List instances)
        assertNotSame("Two successive copies must be different objects", copy1, copy2);
    }
}
