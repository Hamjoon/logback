package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BasicStatusManager_add_6_SDTest {

    @Test
    public void testAdd() {
        BasicStatusManager manager = new BasicStatusManager();

        // First OnConsoleStatusListener should be accepted
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();
        assertTrue("First console listener should be added", manager.add(consoleListener));

        // Adding another OnConsoleStatusListener must be rejected (no duplicates)
        OnConsoleStatusListener anotherConsoleListener = new OnConsoleStatusListener();
        assertFalse("Duplicate console listener should not be added", manager.add(anotherConsoleListener));

        // A regular (non‑console) listener can be added
        StatusListener mockListener1 = Mockito.mock(StatusListener.class);
        assertTrue("First mock listener should be added", manager.add(mockListener1));

        // Another regular listener can also be added
        StatusListener mockListener2 = Mockito.mock(StatusListener.class);
        assertTrue("Second mock listener should be added", manager.add(mockListener2));

        // Adding null must be rejected (defensive programming)
        assertFalse("Null listener should not be added", manager.add((StatusListener) null));
    }
}
