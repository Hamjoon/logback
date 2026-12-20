package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_contextHasStatusListener_1_SDTest {

    @Test
    public void testContextHasStatusListener() {
        // --------------------------------------------------------------------
        // 1. Context with no StatusManager -> should return false
        // --------------------------------------------------------------------
        Context ctxNoManager = Mockito.mock(Context.class);
        Mockito.when(ctxNoManager.getStatusManager()).thenReturn(null);
        assertFalse(StatusUtil.contextHasStatusListener(ctxNoManager));

        // --------------------------------------------------------------------
        // 2. Context with a StatusManager that has no listeners -> false
        // --------------------------------------------------------------------
        StatusManager smEmpty = Mockito.mock(StatusManager.class);
        Mockito.when(smEmpty.getCopyOfStatusListenerList()).thenReturn(Collections.emptyList());

        Context ctxEmpty = Mockito.mock(Context.class);
        Mockito.when(ctxEmpty.getStatusManager()).thenReturn(smEmpty);
        assertFalse(StatusUtil.contextHasStatusListener(ctxEmpty));

        // --------------------------------------------------------------------
        // 3. Context with a StatusManager that has at least one listener -> true
        // --------------------------------------------------------------------
        StatusListener listener = Mockito.mock(StatusListener.class);
        List<StatusListener> listeners = new ArrayList<>();
        listeners.add(listener);

        StatusManager smWith = Mockito.mock(StatusManager.class);
        Mockito.when(smWith.getCopyOfStatusListenerList()).thenReturn(listeners);

        Context ctxWith = Mockito.mock(Context.class);
        Mockito.when(ctxWith.getStatusManager()).thenReturn(smWith);
        assertTrue(StatusUtil.contextHasStatusListener(ctxWith));
    }
}
