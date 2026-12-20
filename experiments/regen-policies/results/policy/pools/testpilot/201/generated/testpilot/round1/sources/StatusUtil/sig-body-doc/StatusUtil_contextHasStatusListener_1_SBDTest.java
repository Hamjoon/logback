package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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

        // 2. Context with a StatusManager that has an empty listener list -> should return false
        ch.qos.logback.core.status.StatusManager emptySm = Mockito.mock(ch.qos.logback.core.status.StatusManager.class);
        Mockito.when(emptySm.getCopyOfStatusListenerList()).thenReturn(Collections.emptyList());
        Context ctxEmptyListeners = Mockito.mock(Context.class);
        Mockito.when(ctxEmptyListeners.getStatusManager()).thenReturn(emptySm);
        assertFalse("Expected false when listener list is empty",
                StatusUtil.contextHasStatusListener(ctxEmptyListeners));

        // 3. Context with a StatusManager that has at least one listener -> should return true
        ch.qos.logback.core.status.StatusListener dummyListener = Mockito.mock(ch.qos.logback.core.status.StatusListener.class);
        List<ch.qos.logback.core.status.StatusListener> listeners = new ArrayList<>();
        listeners.add(dummyListener);
        ch.qos.logback.core.status.StatusManager nonEmptySm = Mockito.mock(ch.qos.logback.core.status.StatusManager.class);
        Mockito.when(nonEmptySm.getCopyOfStatusListenerList()).thenReturn(listeners);
        Context ctxWithListeners = Mockito.mock(Context.class);
        Mockito.when(ctxWithListeners.getStatusManager()).thenReturn(nonEmptySm);
        assertTrue("Expected true when at least one StatusListener is registered",
                StatusUtil.contextHasStatusListener(ctxWithListeners));
    }
}
