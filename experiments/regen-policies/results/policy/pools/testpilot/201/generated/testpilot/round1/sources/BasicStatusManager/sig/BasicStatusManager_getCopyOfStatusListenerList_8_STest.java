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
 * Tests for {@link BasicStatusManager#getCopyOfStatusListenerList()}.
 */
public class BasicStatusManager_getCopyOfStatusListenerList_8_STest {

    @Test
    public void testGetCopyOfStatusListenerList() {
        // Create a fresh manager – it should start with an empty listener list.
        BasicStatusManager manager = new BasicStatusManager();

        List<StatusListener> emptyCopy = manager.getCopyOfStatusListenerList();
        assertNotNull("The returned list must never be null", emptyCopy);
        assertTrue("The list should be empty initially", emptyCopy.isEmpty());

        // Add a concrete listener and verify that the copy reflects the addition.
        StatusListener consoleListener = new OnConsoleStatusListener();
        manager.add(consoleListener);

        List<StatusListener> firstCopy = manager.getCopyOfStatusListenerList();
        assertEquals("Exactly one listener should be present after addition", 1, firstCopy.size());
        assertThat("The copy must contain the added listener", firstCopy, Matchers.contains(consoleListener));

        // The returned list must be a *copy*, not the internal list itself.
        assertNotSame("Each call should return a new list instance", firstCopy, manager.getCopyOfStatusListenerList());

        // Mutate the copy and ensure the manager's internal list is unaffected.
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        firstCopy.add(mockListener); // modify the copy only

        List<StatusListener> secondCopy = manager.getCopyOfStatusListenerList();
        assertEquals("The manager's internal list must remain unchanged after mutating the copy",
                     1, secondCopy.size());
        assertThat("The internal list must not contain the listener added to the copy",
                     secondCopy, Matchers.not(Matchers.hasItem(mockListener)));
    }
}
