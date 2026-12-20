package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link BasicStatusManager#add(StatusListener)}.
 */
public class BasicStatusManager_add_6_SBDTest {

    @Test
    public void testAdd() {
        BasicStatusManager manager = new BasicStatusManager();

        // -----------------------------------------------------------------
        // 1. Adding a generic (non‑console) listener should succeed every time.
        // -----------------------------------------------------------------
        StatusListener genericListener = Mockito.mock(StatusListener.class);
        boolean firstAdd = manager.add(genericListener);
        assertTrue("First addition of generic listener must return true", firstAdd);

        // the listener should now be present in the internal list
        List<StatusListener> listAfterFirst = manager.getCopyOfStatusListenerList();
        assertThat(listAfterFirst, hasItem(genericListener));
        assertEquals("List size should be 1 after first addition", 1, listAfterFirst.size());

        // adding the same instance again is allowed (no duplicate‑class check)
        boolean secondAdd = manager.add(genericListener);
        assertTrue("Second addition of the same generic listener must also return true", secondAdd);

        List<StatusListener> listAfterSecond = manager.getCopyOfStatusListenerList();
        assertEquals("List size should be 2 after adding the same generic listener twice", 2, listAfterSecond.size());

        // -----------------------------------------------------------------
        // 2. Adding an OnConsoleStatusListener is allowed only once.
        // -----------------------------------------------------------------
        OnConsoleStatusListener consoleListener1 = new OnConsoleStatusListener();
        boolean consoleFirstAdd = manager.add(consoleListener1);
        assertTrue("First addition of OnConsoleStatusListener must return true", consoleFirstAdd);

        List<StatusListener> listAfterConsoleFirst = manager.getCopyOfStatusListenerList();
        assertThat(listAfterConsoleFirst, hasItem(consoleListener1));
        assertEquals("List size should be 3 after adding console listener", 3, listAfterConsoleFirst.size());

        // Adding another instance of the same class must be rejected.
        OnConsoleStatusListener consoleListener2 = new OnConsoleStatusListener();
        boolean consoleSecondAdd = manager.add(consoleListener2);
        assertFalse("Second addition of a different OnConsoleStatusListener must return false", consoleSecondAdd);

        // The list must remain unchanged.
        List<StatusListener> listAfterConsoleSecond = manager.getCopyOfStatusListenerList();
        assertEquals("List size must stay 3 after rejected console listener addition", 3, listAfterConsoleSecond.size());
        assertThat("Original console listener must still be present", listAfterConsoleSecond, hasItem(consoleListener1));
        assertThat("Rejected console listener must not be present", listAfterConsoleSecond, not(hasItem(consoleListener2)));

        // Adding the same instance again is also rejected (class‑based check).
        boolean consoleThirdAdd = manager.add(consoleListener1);
        assertFalse("Re‑adding the same OnConsoleStatusListener instance must return false", consoleThirdAdd);
        List<StatusListener> listAfterConsoleThird = manager.getCopyOfStatusListenerList();
        assertEquals("List size must stay 3 after re‑adding the same console listener", 3, listAfterConsoleThird.size());
    }
}
