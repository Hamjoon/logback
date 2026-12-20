package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link StatusUtil#contextHasStatusListener(Context)}.
 */
public class StatusUtil_contextHasStatusListener_1_SBTest {

    @Test
    public void testContextHasStatusListener() {
        // 1. Context with a null StatusManager -> should return false
        Context ctxNoManager = Mockito.mock(Context.class);
        Mockito.when(ctxNoManager.getStatusManager()).thenReturn(null);
        assertFalse(StatusUtil.contextHasStatusListener(ctxNoManager));

        // 2. Context with a StatusManager that returns an empty listener list -> false
        Context ctxEmptyListeners = Mockito.mock(Context.class);
        StatusManager smEmpty = Mockito.mock(StatusManager.class);
        Mockito.when(ctxEmptyListeners.getStatusManager()).thenReturn(smEmpty);
        Mockito.when(smEmpty.getCopyOfStatusListenerList()).thenReturn(Collections.emptyList());
        assertFalse(StatusUtil.contextHasStatusListener(ctxEmptyListeners));

        // 3. Context with a StatusManager that returns a non‑empty listener list -> true
        Context ctxWithListener = Mockito.mock(Context.class);
        StatusManager smWith = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithListener.getStatusManager()).thenReturn(smWith);
        StatusListener dummyListener = Mockito.mock(StatusListener.class);
        List<StatusListener> listeners = Collections.singletonList(dummyListener);
        Mockito.when(smWith.getCopyOfStatusListenerList()).thenReturn(listeners);
        assertTrue(StatusUtil.contextHasStatusListener(ctxWithListener));
    }
}
