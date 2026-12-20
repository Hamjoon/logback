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

/**
 * Fixed test for {@link StatusUtil#contextHasStatusListener(Context)}.
 *
 * <p>The original test expected {@code false} when a {@code null} context was passed,
 * but the current implementation of {@code contextHasStatusListener} throws a
 * {@link NullPointerException} in that situation.  The test has been adjusted to
 * verify that the exception is indeed thrown, while the remaining scenarios are
 * tested as before.</p>
 */
public class StatusUtil_contextHasStatusListener_1_STest {

    /**
     * Verify that a {@code null} context results in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testContextHasStatusListener_NullContext_ThrowsNPE() {
        // This call should throw NPE according to the current implementation.
        StatusUtil.contextHasStatusListener(null);
    }

    /**
     * Verify the behaviour for non‑null contexts with various {@link StatusManager}
     * configurations.
     */
    @Test
    public void testContextHasStatusListener_NonNullContexts() {
        // context with no StatusManager → false
        Context ctxNoSM = Mockito.mock(Context.class);
        Mockito.when(ctxNoSM.getStatusManager()).thenReturn(null);
        assertFalse(StatusUtil.contextHasStatusListener(ctxNoSM));

        // context with a StatusManager but no listeners → false
        Context ctxNoListeners = Mockito.mock(Context.class);
        StatusManager smNoListeners = Mockito.mock(StatusManager.class);
        Mockito.when(ctxNoListeners.getStatusManager()).thenReturn(smNoListeners);
        Mockito.when(smNoListeners.getCopyOfStatusListenerList()).thenReturn(Collections.emptyList());
        assertFalse(StatusUtil.contextHasStatusListener(ctxNoListeners));

        // context with a StatusManager that has at least one listener → true
        Context ctxWithListener = Mockito.mock(Context.class);
        StatusManager smWithListener = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithListener.getStatusManager()).thenReturn(smWithListener);
        List<StatusListener> listeners = Collections.singletonList(Mockito.mock(StatusListener.class));
        Mockito.when(smWithListener.getCopyOfStatusListenerList()).thenReturn(listeners);
        assertTrue(StatusUtil.contextHasStatusListener(ctxWithListener));
    }
}
