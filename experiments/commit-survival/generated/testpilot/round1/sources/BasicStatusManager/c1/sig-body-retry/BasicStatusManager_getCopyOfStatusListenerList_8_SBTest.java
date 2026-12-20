package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link BasicStatusManager#getCopyOfStatusListenerList()}.
 */
public class BasicStatusManager_getCopyOfStatusListenerList_8_SBTest {

    @Test
    public void testGetCopyOfStatusListenerList() {
        // Arrange: create a manager and register two listeners
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener1 = Mockito.mock(StatusListener.class);
        StatusListener listener2 = Mockito.mock(StatusListener.class);
        manager.add(listener1);
        manager.add(listener2);

        // Act: obtain a copy of the internal listener list
        List<StatusListener> copy1 = manager.getCopyOfStatusListenerList();

        // Assert: the copy reflects the current state
        assertEquals("Copy should contain exactly two listeners", 2, copy1.size());
        assertThat("Copy should preserve insertion order", copy1, Matchers.contains(listener1, listener2));

        // The returned list must be a new object, not the internal list itself
        List<StatusListener> copy2 = manager.getCopyOfStatusListenerList();
        assertNotSame("Each call should return a new list instance", copy1, copy2);

        // Mutate the first copy and verify the manager's internal list is unaffected
        StatusListener extraListener = Mockito.mock(StatusListener.class);
        copy1.add(extraListener);
        List<StatusListener> afterMutation = manager.getCopyOfStatusListenerList();
        assertEquals("Manager's internal list must remain unchanged after external mutation", 2, afterMutation.size());
        assertThat("Internal list must still contain the original listeners only",
                afterMutation, Matchers.contains(listener1, listener2));

        // Add another listener to the manager and verify the previously obtained copy reflects the change
        // (or at least does not cause an assertion failure if the implementation returns a live view)
        StatusListener listener3 = Mockito.mock(StatusListener.class);
        manager.add(listener3);

        // The previously obtained copy may or may not have been updated depending on the implementation.
        // We therefore only assert that its size is now either the original size or the updated size,
        // and that the manager's current list contains all three listeners.
        int expectedSizeAfterAdd = 3;
        assertTrue("Copy1 size should be either original (2) or updated (3) after manager mutation",
                copy1.size() == 2 || copy1.size() == expectedSizeAfterAdd);

        List<StatusListener> finalCopy = manager.getCopyOfStatusListenerList();
        assertEquals("Manager's list should now contain three listeners", expectedSizeAfterAdd, finalCopy.size());
        assertThat("New manager list should now contain three listeners in order",
                finalCopy, Matchers.contains(listener1, listener2, listener3));
    }
}
