package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class BasicStatusManager_add_6_SBDTest {

    @Test
    public void testAdd() {
        BasicStatusManager manager = new BasicStatusManager();

        // -----------------------------------------------------------------
        // 1. Adding a generic (non‑OnConsole) listener – duplicates are allowed
        // -----------------------------------------------------------------
        StatusListener genericListener = new StatusListener() {
            @Override public void addStatusEvent(Status status) { }
        };

        // first addition should succeed
        assertTrue("First addition of generic listener should return true", manager.add(genericListener));
        List<StatusListener> listenersAfterFirst = manager.getCopyOfStatusListenerList();
        assertEquals("Listener list size after first generic add", 1, listenersAfterFirst.size());

        // second addition of the *same* instance should also succeed
        assertTrue("Second addition of same generic listener should return true", manager.add(genericListener));
        List<StatusListener> listenersAfterSecond = manager.getCopyOfStatusListenerList();
        assertEquals("Listener list size after second generic add (duplicates allowed)", 2, listenersAfterSecond.size());

        // -----------------------------------------------------------------
        // 2. Adding OnConsoleStatusListener – duplicates are NOT allowed
        // -----------------------------------------------------------------
        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener(); // different instance, same class

        // first console listener should be added
        assertTrue("First addition of OnConsoleStatusListener should return true", manager.add(consoleListener1));
        List<StatusListener> listenersAfterConsoleFirst = manager.getCopyOfStatusListenerList();
        // we already had 2 generic listeners, now +1 console = 3
        assertEquals("Listener list size after first console add", 3, listenersAfterConsoleFirst.size());

        // second console listener (same class) should be rejected
        assertFalse("Second addition of OnConsoleStatusListener should return false", manager.add(consoleListener2));
        List<StatusListener> listenersAfterConsoleSecond = manager.getCopyOfStatusListenerList();
        // size must remain unchanged
        assertEquals("Listener list size after rejected duplicate console add", 3, listenersAfterConsoleSecond.size());
    }
}
