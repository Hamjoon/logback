package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;

/**
 * Tests for {@link StatusUtil#contextHasStatusListener(Context)}.
 */
public class StatusUtil_contextHasStatusListener_1_STest {

    @Test
    public void testContextHasStatusListener() {
        // -----------------------------------------------------------------
        // Scenario 1: the context has NO status listeners -> should return false
        // -----------------------------------------------------------------
        Context ctxNoListener = Mockito.mock(Context.class);
        StatusManager smNoListener = Mockito.mock(StatusManager.class);
        Mockito.when(ctxNoListener.getStatusManager()).thenReturn(smNoListener);
        Mockito.when(smNoListener.getCopyOfStatusListenerList())
               .thenReturn(Collections.emptyList());

        assertFalse("Expected false when no StatusListener is attached",
                    StatusUtil.contextHasStatusListener(ctxNoListener));

        // -----------------------------------------------------------------
        // Scenario 2: the context HAS a status listener -> should return true
        // -----------------------------------------------------------------
        Context ctxWithListener = Mockito.mock(Context.class);
        StatusManager smWithListener = Mockito.mock(StatusManager.class);
        StatusListener listener = Mockito.mock(StatusListener.class);
        Mockito.when(ctxWithListener.getStatusManager()).thenReturn(smWithListener);
        Mockito.when(smWithListener.getCopyOfStatusListenerList())
               .thenReturn(Collections.singletonList(listener));

        assertTrue("Expected true when a StatusListener is attached",
                   StatusUtil.contextHasStatusListener(ctxWithListener));
    }
}
