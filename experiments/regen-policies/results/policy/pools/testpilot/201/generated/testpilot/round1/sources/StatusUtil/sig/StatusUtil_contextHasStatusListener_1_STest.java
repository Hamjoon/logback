package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link StatusUtil#contextHasStatusListener(Context)}.
 */
public class StatusUtil_contextHasStatusListener_1_STest {

    @Test
    public void testContextHasStatusListener() {
        // ----- scenario 1: context is null -> should return false
        assertFalse(StatusUtil.contextHasStatusListener(null));

        // ----- scenario 2: context has no StatusListener attached -> should return false
        Context ctxNoListener = Mockito.mock(Context.class);
        StatusManager smNoListener = Mockito.mock(StatusManager.class);
        Mockito.when(ctxNoListener.getStatusManager()).thenReturn(smNoListener);
        Mockito.when(smNoListener.getCopyOfStatusListenerList()).thenReturn(Collections.emptyList());

        assertFalse(StatusUtil.contextHasStatusListener(ctxNoListener));

        // ----- scenario 3: context has at least one StatusListener -> should return true
        Context ctxWithListener = Mockito.mock(Context.class);
        StatusManager smWithListener = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithListener.getStatusManager()).thenReturn(smWithListener);

        // create a dummy listener
        StatusListener dummyListener = Mockito.mock(StatusListener.class);
        List<StatusListener> listeners = new ArrayList<>();
        listeners.add(dummyListener);
        Mockito.when(smWithListener.getCopyOfStatusListenerList()).thenReturn(listeners);

        assertTrue(StatusUtil.contextHasStatusListener(ctxWithListener));
    }
}
