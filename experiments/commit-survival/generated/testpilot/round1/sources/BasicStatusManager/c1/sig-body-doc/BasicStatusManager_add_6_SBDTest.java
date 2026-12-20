package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BasicStatusManager_add_6_SBDTest {

    @Test
    public void testAdd() {
        BasicStatusManager manager = new BasicStatusManager();

        // 1. Add a regular (non‑console) listener – should succeed.
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        assertTrue("First addition of mock listener should return true", manager.add(mockListener));

        List<StatusListener> listeners = manager.getCopyOfStatusListenerList();
        assertThat(listeners, hasSize(1));
        assertThat(listeners, hasItem(mockListener));

        // 2. Add the same regular listener again – duplicates are allowed for non‑console listeners.
        assertTrue("Second addition of same mock listener should also return true", manager.add(mockListener));
        listeners = manager.getCopyOfStatusListenerList();
        assertThat(listeners, hasSize(2)); // duplicate entry present

        // 3. Add an OnConsoleStatusListener – first instance should be accepted.
        OnConsoleStatusListener console1 = new OnConsoleStatusListener();
        assertTrue("First OnConsoleStatusListener should be added", manager.add(console1));

        listeners = manager.getCopyOfStatusListenerList();
        assertThat(listeners, hasItem(console1));
        int sizeAfterFirstConsole = listeners.size();

        // 4. Attempt to add a second OnConsoleStatusListener – should be rejected.
        OnConsoleStatusListener console2 = new OnConsoleStatusListener();
        assertFalse("Second OnConsoleStatusListener should be rejected", manager.add(console2));

        listeners = manager.getCopyOfStatusListenerList();
        assertThat("List size must remain unchanged after rejected addition",
                listeners, hasSize(sizeAfterFirstConsole));
        assertThat("Rejected console listener must not be present",
                listeners, not(hasItem(console2)));
    }
}
