package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class BasicStatusManager_add_6_SBDTest {

    @Test
    public void testAdd() throws Exception {
        BasicStatusManager manager = new BasicStatusManager();

        // 1. First OnConsoleStatusListener should be added successfully.
        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        assertTrue("First console listener should be added", manager.add(consoleListener1));

        // 2. Adding another OnConsoleStatusListener must be rejected (duplicate not allowed).
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();
        assertFalse("Second console listener should be rejected", manager.add(consoleListener2));

        // 3. A generic StatusListener (mock) can be added multiple times.
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        assertTrue("First mock listener should be added", manager.add(mockListener));
        assertTrue("Second mock listener should also be added", manager.add(mockListener));

        // 4. Verify internal state via reflection.
        Field listField = BasicStatusManager.class.getDeclaredField("statusListenerList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<StatusListener> listeners = (List<StatusListener>) listField.get(manager);

        // Expected: consoleListener1, mockListener, mockListener (total 3)
        assertEquals("There should be exactly three listeners registered", 3, listeners.size());
        assertSame("First listener should be the console listener", consoleListener1, listeners.get(0));
        assertSame("Second listener should be the first mock listener", mockListener, listeners.get(1));
        assertSame("Third listener should be the second mock listener (same instance)", mockListener, listeners.get(2));
    }
}
