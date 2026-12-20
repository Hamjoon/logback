package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_contextHasStatusListener_1_SBTest {

    @Test
    public void testContextHasStatusListener() {
        // 1) Context with null StatusManager -> should return false
        Context ctxWithNullSM = Mockito.mock(Context.class);
        Mockito.when(ctxWithNullSM.getStatusManager()).thenReturn(null);
        assertFalse(StatusUtil.contextHasStatusListener(ctxWithNullSM));

        // 2) Context with a StatusManager that returns an empty listener list -> should return false
        Context ctxWithEmptyList = Mockito.mock(Context.class);
        StatusManager mockSM = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithEmptyList.getStatusManager()).thenReturn(mockSM);
        Mockito.when(mockSM.getCopyOfStatusListenerList()).thenReturn(Collections.emptyList());
        assertFalse(StatusUtil.contextHasStatusListener(ctxWithEmptyList));

        // 3) Context with a StatusManager that returns a non‑empty listener list -> should return true
        Context ctxWithListeners = Mockito.mock(Context.class);
        StatusManager mockSMWithListeners = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithListeners.getStatusManager()).thenReturn(mockSMWithListeners);
        StatusListener dummyListener = Mockito.mock(StatusListener.class);
        List<StatusListener> listenerList = Collections.singletonList(dummyListener);
        Mockito.when(mockSMWithListeners.getCopyOfStatusListenerList()).thenReturn(listenerList);
        assertTrue(StatusUtil.contextHasStatusListener(ctxWithListeners));
    }
}
