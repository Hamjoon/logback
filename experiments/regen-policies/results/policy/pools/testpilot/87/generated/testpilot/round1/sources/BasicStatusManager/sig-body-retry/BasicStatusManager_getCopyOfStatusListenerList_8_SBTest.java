package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link BasicStatusManager#getCopyOfStatusListenerList()}.
 *
 * <p>
 * The {@link BasicStatusManager} does not allow more than one listener of the same
 * concrete class to be registered. Adding a second {@link OnConsoleStatusListener}
 * therefore does not increase the number of stored listeners. The test has been
 * adjusted to reflect this behaviour.
 * </p>
 */
public class BasicStatusManager_getCopyOfStatusListenerList_8_SBTest {

    @Test
    public void testGetCopyOfStatusListenerList() {
        // Arrange: create a manager and register two listeners of the same class
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener1 = new OnConsoleStatusListener();
        StatusListener listener2 = new OnConsoleStatusListener(); // same class as listener1

        manager.add(listener1);
        manager.add(listener2); // will be ignored because a listener of this class already exists

        // Act: obtain a copy of the internal listener list
        List<StatusListener> copy1 = manager.getCopyOfStatusListenerList();

        // Assert: the copy contains exactly the first listener we added
        assertThat(copy1, Matchers.containsInAnyOrder(listener1));
        assertEquals("Only one listener of a given class should be stored", 1, copy1.size());

        // The returned list must be a new object (not the internal list itself)
        List<StatusListener> copy2 = manager.getCopyOfStatusListenerList();
        assertNotSame("Each call should return a new list instance", copy1, copy2);

        // Mutate the first copy and verify it does not affect the manager's internal state
        copy1.clear();
        assertTrue("Clearing the copy must not clear the manager's list", copy1.isEmpty());

        // Retrieve a fresh copy and ensure the manager still holds the listener
        List<StatusListener> freshCopy = manager.getCopyOfStatusListenerList();
        assertEquals("Manager's internal list should remain unchanged", 1, freshCopy.size());
        assertThat(freshCopy, Matchers.containsInAnyOrder(listener1));
    }
}
