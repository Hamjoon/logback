package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class BasicStatusManager_add_6_SBTest {

    @Test
    public void testAdd() throws Exception {
        BasicStatusManager manager = new BasicStatusManager();

        // 1. Add a generic (mock) listener – should succeed and be stored.
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        assertTrue("First addition of mock listener should return true", manager.add(mockListener));

        // Verify internal list contains the mock listener.
        Field listField = BasicStatusManager.class.getDeclaredField("statusListenerList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<StatusListener> listeners = (List<StatusListener>) listField.get(manager);
        assertEquals("Listener list size after first add", 1, listeners.size());
        assertTrue("Listener list should contain the mock listener", listeners.contains(mockListener));

        // 2. Add the same mock instance again – not an OnConsoleStatusListener, so it should be added again.
        assertTrue("Second addition of same mock listener should return true", manager.add(mockListener));
        assertEquals("Listener list size after adding duplicate mock", 2, listeners.size());

        // 3. Add an OnConsoleStatusListener for the first time – should succeed.
        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        assertTrue("First addition of OnConsoleStatusListener should return true", manager.add(consoleListener1));
        assertEquals("Listener list size after adding first console listener", 3, listeners.size());
        assertTrue("List should contain the first console listener", listeners.contains(consoleListener1));

        // 4. Add another OnConsoleStatusListener (different instance, same class) – should be rejected.
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();
        assertFalse("Second addition of OnConsoleStatusListener should return false", manager.add(consoleListener2));
        assertEquals("Listener list size should remain unchanged after rejected duplicate console listener", 3, listeners.size());
        assertFalse("List should not contain the second console listener", listeners.contains(consoleListener2));
    }
}
