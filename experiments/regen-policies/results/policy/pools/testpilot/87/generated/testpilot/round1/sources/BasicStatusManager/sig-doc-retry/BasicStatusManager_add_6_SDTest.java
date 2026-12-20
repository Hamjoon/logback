package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class BasicStatusManager_add_6_SDTest {

    @Test
    public void testAdd() {
        // Create the manager under test
        BasicStatusManager manager = new BasicStatusManager();

        // 1. Adding the first OnConsoleStatusListener should succeed
        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        boolean firstAddResult = manager.add(consoleListener1);
        assertTrue("First OnConsoleStatusListener should be added", firstAddResult);

        // 2. Adding a second OnConsoleStatusListener should be rejected (no duplicates)
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();
        boolean secondAddResult = manager.add(consoleListener2);
        assertFalse("Second OnConsoleStatusListener should NOT be added (duplicate)", secondAddResult);

        // Verify that only one listener is present
        List<StatusListener> listenersAfterConsole = manager.getCopyOfStatusListenerList();
        assertEquals("Only one listener should be present after duplicate attempt", 1, listenersAfterConsole.size());
        assertTrue("The present listener must be the first console listener",
                listenersAfterConsole.get(0) == consoleListener1);

        // 3. Adding a non‑OnConsoleStatusListener (e.g., a mock) should be allowed
        StatusListener genericListener = new StatusListener() {
            @Override
            public void addStatusEvent(Status status) { /* no‑op */ }
        };
        boolean genericAddResult = manager.add(genericListener);
        assertTrue("Generic StatusListener should be added", genericAddResult);

        // Verify that the list now contains both listeners
        List<StatusListener> finalListeners = manager.getCopyOfStatusListenerList();
        assertEquals("Two listeners should be present after adding generic listener", 2, finalListeners.size());
        assertTrue("List must contain the original console listener",
                finalListeners.contains(consoleListener1));
        assertTrue("List must contain the generic listener",
                finalListeners.contains(genericListener));
    }
}
