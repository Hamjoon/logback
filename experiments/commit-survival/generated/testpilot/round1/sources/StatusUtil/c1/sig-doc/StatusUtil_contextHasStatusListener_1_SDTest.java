package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_contextHasStatusListener_1_SDTest {

    @Test
    public void testContextHasStatusListener() {
        // ----- scenario 1: no listeners registered -----
        Context ctxNoListener = Mockito.mock(Context.class);
        StatusManager smNoListener = Mockito.mock(StatusManager.class);
        Mockito.when(ctxNoListener.getStatusManager()).thenReturn(smNoListener);
        Mockito.when(smNoListener.getCopyOfStatusListenerList())
               .thenReturn(Collections.emptyList());

        assertFalse("Expected false when no StatusListener is registered",
                StatusUtil.contextHasStatusListener(ctxNoListener));

        // ----- scenario 2: at least one listener registered -----
        Context ctxWithListener = Mockito.mock(Context.class);
        StatusManager smWithListener = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithListener.getStatusManager()).thenReturn(smWithListener);
        List<StatusListener> listeners = Collections.singletonList(Mockito.mock(StatusListener.class));
        Mockito.when(smWithListener.getCopyOfStatusListenerList())
               .thenReturn(listeners);

        assertTrue("Expected true when a StatusListener is registered",
                StatusUtil.contextHasStatusListener(ctxWithListener));
    }
}
