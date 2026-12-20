package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#contextHasStatusListener(Context)}.
 */
public class StatusUtil_contextHasStatusListener_1_SBDTest {

    @Test
    public void testContextHasStatusListener() {
        // 1. Context with no StatusManager -> should return false
        Context ctxNoManager = Mockito.mock(Context.class);
        Mockito.when(ctxNoManager.getStatusManager()).thenReturn(null);
        assertFalse("Expected false when StatusManager is null",
                StatusUtil.contextHasStatusListener(ctxNoManager));

        // 2. Context with a StatusManager that has an empty listener list -> false
        StatusManager emptyManager = Mockito.mock(StatusManager.class);
        Mockito.when(emptyManager.getCopyOfStatusListenerList()).thenReturn(Collections.emptyList());
        Context ctxEmptyListeners = Mockito.mock(Context.class);
        Mockito.when(ctxEmptyListeners.getStatusManager()).thenReturn(emptyManager);
        assertFalse("Expected false when listener list is empty",
                StatusUtil.contextHasStatusListener(ctxEmptyListeners));

        // 3. Context with a StatusManager that has at least one listener -> true
        StatusListener dummyListener = Mockito.mock(StatusListener.class);
        List<StatusListener> listeners = new ArrayList<>();
        listeners.add(dummyListener);
        StatusManager populatedManager = Mockito.mock(StatusManager.class);
        Mockito.when(populatedManager.getCopyOfStatusListenerList()).thenReturn(listeners);
        Context ctxWithListeners = Mockito.mock(Context.class);
        Mockito.when(ctxWithListeners.getStatusManager()).thenReturn(populatedManager);
        assertTrue("Expected true when at least one StatusListener is registered",
                StatusUtil.contextHasStatusListener(ctxWithListeners));
    }
}
