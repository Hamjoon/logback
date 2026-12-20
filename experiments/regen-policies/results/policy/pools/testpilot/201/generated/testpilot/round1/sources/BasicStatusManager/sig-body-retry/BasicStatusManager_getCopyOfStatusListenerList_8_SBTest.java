package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link BasicStatusManager#getCopyOfStatusListenerList()}.
 */
public class BasicStatusManager_getCopyOfStatusListenerList_8_SBTest {

    @Test
    public void testGetCopyOfStatusListenerList() {
        // Arrange: create a manager and register two *different* listeners
        BasicStatusManager manager = new BasicStatusManager();

        // First listener – the standard console listener
        StatusListener listener1 = new OnConsoleStatusListener();

        // Second listener – a simple custom implementation to avoid duplicate‑type filtering
        StatusListener listener2 = new StatusListener() {
            @Override
            public void addStatusEvent(ch.qos.logback.core.status.Status status) {
                // no‑op
            }

            @Override
            public void addInfo(String msg) {
                // no‑op
            }

            @Override
            public void addInfo(String msg, Throwable ex) {
                // no‑op
            }

            @Override
            public void addWarn(String msg) {
                // no‑op
            }

            @Override
            public void addWarn(String msg, Throwable ex) {
                // no‑op
            }

            @Override
            public void addError(String msg) {
                // no‑op
            }

            @Override
            public void addError(String msg, Throwable ex) {
                // no‑op
            }
        };

        manager.add(listener1);
        manager.add(listener2);

        // Act: obtain a copy of the internal listener list
        List<StatusListener> copy1 = manager.getCopyOfStatusListenerList();

        // Assert: the copy reflects the current state
        assertEquals("Copy should contain exactly two listeners", 2, copy1.size());
        assertTrue("Copy should contain listener1", copy1.contains(listener1));
        assertTrue("Copy should contain listener2", copy1.contains(listener2));

        // The returned list must be a new object (not the internal list)
        List<StatusListener> copy2 = manager.getCopyOfStatusListenerList();
        assertNotSame("Each call should return a new list instance", copy1, copy2);

        // Modifying the copy must not affect the manager's internal list
        StatusListener extraListener = new OnConsoleStatusListener();
        copy1.add(extraListener); // mutate the copy
        assertEquals("Manager's list size must remain unchanged after mutating the copy",
                2, manager.getCopyOfStatusListenerList().size());
        assertFalse("Manager's list must not contain the extra listener added to the copy",
                manager.getCopyOfStatusListenerList().contains(extraListener));

        // Removing an element from the copy must also leave the manager untouched
        copy2.remove(listener1);
        assertEquals("Manager's list size must remain unchanged after removing from the copy",
                2, manager.getCopyOfStatusListenerList().size());
        assertTrue("Manager's list must still contain listener1 after removal from the copy",
                manager.getCopyOfStatusListenerList().contains(listener1));
    }
}
