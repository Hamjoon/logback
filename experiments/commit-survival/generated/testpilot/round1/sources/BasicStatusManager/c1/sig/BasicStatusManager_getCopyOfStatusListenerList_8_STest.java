package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Test for {@link BasicStatusManager#getCopyOfStatusListenerList()}.
 */
public class BasicStatusManager_getCopyOfStatusListenerList_8_STest {

    @Test
    public void testGetCopyOfStatusListenerList() {
        // Create a fresh manager – it should start with an empty listener list.
        BasicStatusManager manager = new BasicStatusManager();
        assertTrue("Initial listener list must be empty", manager.getCopyOfStatusListenerList().isEmpty());

        // Add a concrete listener and verify that the copy reflects it.
        StatusListener listener1 = new OnConsoleStatusListener();
        manager.add(listener1);
        List<StatusListener> copyAfterFirstAdd = manager.getCopyOfStatusListenerList();
        assertEquals("Listener list should contain exactly one element after first add", 1, copyAfterFirstAdd.size());
        assertSame("The stored listener must be the one that was added", listener1, copyAfterFirstAdd.get(0));

        // Modify the returned copy and ensure the manager's internal list is unaffected.
        copyAfterFirstAdd.clear();
        List<StatusListener> copyAfterModification = manager.getCopyOfStatusListenerList();
        assertEquals("Internal list must remain unchanged after mutating the copy", 1, copyAfterModification.size());

        // Add a second listener (using a mock) and verify that both listeners appear in the copy.
        StatusListener listener2 = Mockito.mock(StatusListener.class);
        manager.add(listener2);
        List<StatusListener> copyAfterSecondAdd = manager.getCopyOfStatusListenerList();
        assertThat("Both listeners must be present after second add",
                copyAfterSecondAdd, Matchers.containsInAnyOrder(listener1, listener2));

        // Finally, ensure that each call returns a new list instance (i.e., a true copy).
        List<StatusListener> firstCopy = manager.getCopyOfStatusListenerList();
        List<StatusListener> secondCopy = manager.getCopyOfStatusListenerList();
        assertNotSame("Each call should return a distinct list instance", firstCopy, secondCopy);
    }
}
