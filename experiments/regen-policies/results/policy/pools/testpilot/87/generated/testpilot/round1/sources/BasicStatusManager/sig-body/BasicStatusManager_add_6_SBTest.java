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

        // ---- 1. Add a console listener (first time) ----
        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        boolean firstAddResult = manager.add(consoleListener1);
        assertTrue("First console listener should be added", firstAddResult);

        // Verify internal list size is 1
        List<?> listeners = getStatusListenerList(manager);
        assertEquals("List should contain exactly one listener after first add", 1, listeners.size());

        // ---- 2. Add another console listener (same class) ----
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();
        boolean secondAddResult = manager.add(consoleListener2);
        assertFalse("Second console listener of same class should be rejected", secondAddResult);

        // List size must remain unchanged
        listeners = getStatusListenerList(manager);
        assertEquals("List size should stay 1 after rejected duplicate console listener", 1, listeners.size());

        // ---- 3. Add a generic (non‑console) listener ----
        StatusListener genericListener1 = Mockito.mock(StatusListener.class);
        boolean genericFirstAdd = manager.add(genericListener1);
        assertTrue("First generic listener should be added", genericFirstAdd);

        listeners = getStatusListenerList(manager);
        assertEquals("List should now contain two listeners", 2, listeners.size());

        // ---- 4. Add another generic listener of the same mock type ----
        StatusListener genericListener2 = Mockito.mock(StatusListener.class);
        boolean genericSecondAdd = manager.add(genericListener2);
        assertTrue("Second generic listener should also be added (duplicates allowed)", genericSecondAdd);

        listeners = getStatusListenerList(manager);
        assertEquals("List should contain three listeners after adding two generic ones", 3, listeners.size());
    }

    /**
     * Helper that uses reflection to obtain the private {@code statusListenerList}
     * field from {@link BasicStatusManager}.
     */
    @SuppressWarnings("unchecked")
    private List<?> getStatusListenerList(BasicStatusManager manager) throws Exception {
        Field listField = BasicStatusManager.class.getDeclaredField("statusListenerList");
        listField.setAccessible(true);
        return (List<?>) listField.get(manager);
    }
}
