package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BasicStatusManager_add_6_SBTest {

    @Test
    public void testAdd() {
        // Create a fresh manager for this test
        BasicStatusManager manager = new BasicStatusManager();

        // 1. Adding a regular (non‑console) listener should always succeed
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        assertTrue("First addition of a regular listener should return true", manager.add(mockListener));
        // Adding the same regular listener again should also succeed (no duplicate check for this type)
        assertTrue("Second addition of the same regular listener should also return true", manager.add(mockListener));

        // 2. Adding an OnConsoleStatusListener the first time should succeed
        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        assertTrue("First addition of OnConsoleStatusListener should return true", manager.add(consoleListener1));

        // 3. Adding another OnConsoleStatusListener (same class) should be rejected
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();
        assertFalse("Second addition of OnConsoleStatusListener should return false", manager.add(consoleListener2));
    }
}
