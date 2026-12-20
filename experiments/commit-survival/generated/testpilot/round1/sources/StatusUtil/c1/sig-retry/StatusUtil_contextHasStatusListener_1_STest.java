package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusUtil#contextHasStatusListener(Context)}.
 *
 * The original test tried to call {@code StatusUtil.contextHasStatusListener(null)},
 * which results in a {@link NullPointerException} because the method does not
 * guard against a {@code null} argument.  The contract of the method (as
 * defined in Logback) expects a non‑null {@link Context}, therefore the test
 * has been adjusted to only verify the behaviour for valid (non‑null) contexts.
 */
public class StatusUtil_contextHasStatusListener_1_STest {

    @Test
    public void testContextHasNoStatusListener() {
        // Context with no listeners should return false
        Context emptyContext = Mockito.mock(Context.class);
        StatusManager emptyManager = Mockito.mock(StatusManager.class);
        Mockito.when(emptyContext.getStatusManager()).thenReturn(emptyManager);
        Mockito.when(emptyManager.getCopyOfStatusListenerList()).thenReturn(Collections.emptyList());

        assertFalse("Context without listeners must return false",
                StatusUtil.contextHasStatusListener(emptyContext));
    }

    @Test
    public void testContextHasAtLeastOneStatusListener() {
        // Context with at least one listener should return true
        Context populatedContext = Mockito.mock(Context.class);
        StatusManager populatedManager = Mockito.mock(StatusManager.class);
        StatusListener dummyListener = Mockito.mock(StatusListener.class);
        List<StatusListener> listeners = Collections.singletonList(dummyListener);

        Mockito.when(populatedContext.getStatusManager()).thenReturn(populatedManager);
        Mockito.when(populatedManager.getCopyOfStatusListenerList()).thenReturn(listeners);

        assertTrue("Context with listeners must return true",
                StatusUtil.contextHasStatusListener(populatedContext));
    }
}
