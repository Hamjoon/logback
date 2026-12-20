package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#contextHasStatusListener(Context)}.
 */
public class StatusUtil_contextHasStatusListener_1_SBTest {

    @Test
    public void testContextHasStatusListener() {
        // Mock a Context and a StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // 1. Context with null StatusManager -> should return false
        Mockito.when(mockContext.getStatusManager()).thenReturn(null);
        assertFalse("Expected false when StatusManager is null",
                StatusUtil.contextHasStatusListener(mockContext));

        // 2. Context with a StatusManager that returns null listener list -> false
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(null);
        assertFalse("Expected false when listener list is null",
                StatusUtil.contextHasStatusListener(mockContext));

        // 3. Context with a StatusManager that returns an empty listener list -> false
        Mockito.when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(new ArrayList<>());
        assertFalse("Expected false when listener list is empty",
                StatusUtil.contextHasStatusListener(mockContext));

        // 4. Context with a StatusManager that returns a non‑empty listener list -> true
        List<StatusListener> listeners = new ArrayList<>();
        listeners.add(Mockito.mock(StatusListener.class));
        Mockito.when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(listeners);
        assertTrue("Expected true when listener list contains at least one listener",
                StatusUtil.contextHasStatusListener(mockContext));
    }
}
