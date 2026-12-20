package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#add(StatusListener)}.
 */
public class BasicStatusManager_add_6_SDTest {

    @Test
    public void testAdd() {
        // Create the manager under test
        BasicStatusManager manager = new BasicStatusManager();

        // 1. Adding an OnConsoleStatusListener should succeed the first time
        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        assertTrue("First OnConsoleStatusListener should be added", manager.add(consoleListener1));

        // 2. Adding a second OnConsoleStatusListener must be rejected (no duplicates)
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();
        assertFalse("Second OnConsoleStatusListener should be rejected", manager.add(consoleListener2));

        // Verify that only one listener is present after the duplicate attempt
        assertEquals("Exactly one listener should be registered", 1, manager.getCopyOfStatusListenerList().size());

        // 3. Adding a generic (non‑console) listener should succeed, even if added twice
        StatusListener genericListener = Mockito.mock(StatusListener.class);
        assertTrue("First generic listener should be added", manager.add(genericListener));
        assertTrue("Second generic listener (same instance) should also be added", manager.add(genericListener));

        // Verify total number of listeners (1 console + 2 generic = 3)
        assertEquals("Three listeners should be registered", 3, manager.getCopyOfStatusListenerList().size());
    }
}
