package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class BasicStatusManager_add_6_SBTest {

    @Test
    public void testAdd() {
        BasicStatusManager manager = new BasicStatusManager();

        // 1) Adding a generic (mock) listener should succeed and be stored.
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        assertTrue("First addition of mock listener must return true", manager.add(mockListener));

        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertEquals("There should be exactly one listener after first add", 1, listeners.size());
        assertSame("The stored listener must be the mock we added", mockListener, listeners.get(0));

        // 2) Adding an OnConsoleStatusListener for the first time should succeed.
        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        assertTrue("First addition of OnConsoleStatusListener must return true", manager.add(consoleListener1));

        listeners = manager.getCopyOfStatusListenerList();
        assertEquals("There should be two listeners after adding console listener", 2, listeners.size());

        // 3) Adding another OnConsoleStatusListener (same class) must be rejected.
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();
        assertFalse("Second addition of OnConsoleStatusListener must return false", manager.add(consoleListener2));

        listeners = manager.getCopyOfStatusListenerList();
        assertEquals("Listener count must remain unchanged after duplicate console listener", 2, listeners.size());

        // Verify that the existing console listener is still the first instance we added.
        assertTrue("The stored console listener should be the first instance",
                listeners.contains(consoleListener1));
        assertFalse("The stored list must not contain the second console instance",
                listeners.contains(consoleListener2));
    }
}
