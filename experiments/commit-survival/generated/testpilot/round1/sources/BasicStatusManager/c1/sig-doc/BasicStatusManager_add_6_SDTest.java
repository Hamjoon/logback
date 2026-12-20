package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#add(StatusListener)}.
 * Verifies that duplicate {@link OnConsoleStatusListener} installations are rejected,
 * while other listeners can be added repeatedly.
 */
public class BasicStatusManager_add_6_SDTest {

    @Test
    public void testAdd() {
        BasicStatusManager manager = new BasicStatusManager();

        // First OnConsoleStatusListener should be accepted.
        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        assertTrue("First OnConsoleStatusListener should be added", manager.add(consoleListener1));

        // A second OnConsoleStatusListener (different instance) must be rejected.
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();
        assertFalse("Duplicate OnConsoleStatusListener should be rejected", manager.add(consoleListener2));

        // A generic StatusListener (mock) should be accepted.
        StatusListener mockListener1 = Mockito.mock(StatusListener.class);
        assertTrue("First generic StatusListener should be added", manager.add(mockListener1));

        // Another generic StatusListener should also be accepted.
        StatusListener mockListener2 = Mockito.mock(StatusListener.class);
        assertTrue("Second generic StatusListener should be added", manager.add(mockListener2));
    }
}
