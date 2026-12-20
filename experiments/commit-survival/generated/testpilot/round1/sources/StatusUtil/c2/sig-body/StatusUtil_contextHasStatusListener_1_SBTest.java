package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link StatusUtil#contextHasStatusListener(Context)}.
 */
public class StatusUtil_contextHasStatusListener_1_SBTest {

    @Test
    public void testContextHasStatusListener() {
        // -----------------------------------------------------------------
        // 1. Context with no StatusManager -> should return false
        // -----------------------------------------------------------------
        Context ctxNoManager = Mockito.mock(Context.class);
        Mockito.when(ctxNoManager.getStatusManager()).thenReturn(null);
        assertFalse("Expected false when StatusManager is null",
                StatusUtil.contextHasStatusListener(ctxNoManager));

        // -----------------------------------------------------------------
        // 2. Context with a StatusManager but an empty listener list -> false
        // -----------------------------------------------------------------
        Context ctxEmptyListeners = Mockito.mock(Context.class);
        StatusManager smEmpty = Mockito.mock(StatusManager.class);
        Mockito.when(ctxEmptyListeners.getStatusManager()).thenReturn(smEmpty);
        Mockito.when(smEmpty.getCopyOfStatusListenerList()).thenReturn(Collections.emptyList());
        assertFalse("Expected false when listener list is empty",
                StatusUtil.contextHasStatusListener(ctxEmptyListeners));

        // -----------------------------------------------------------------
        // 3. Context with a StatusManager and a non‑empty listener list -> true
        // -----------------------------------------------------------------
        Context ctxWithListeners = Mockito.mock(Context.class);
        StatusManager smWith = Mockito.mock(StatusManager.class);
        List<StatusListener> listeners = new ArrayList<>();
        listeners.add(Mockito.mock(StatusListener.class)); // at least one listener
        Mockito.when(ctxWithListeners.getStatusManager()).thenReturn(smWith);
        Mockito.when(smWith.getCopyOfStatusListenerList()).thenReturn(listeners);
        assertTrue("Expected true when listener list contains at least one element",
                StatusUtil.contextHasStatusListener(ctxWithListeners));
    }
}
