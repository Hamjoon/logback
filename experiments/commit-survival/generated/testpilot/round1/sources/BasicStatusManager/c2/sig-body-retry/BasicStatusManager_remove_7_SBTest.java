package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#remove(StatusListener)}.
 */
public class BasicStatusManager_remove_7_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create manager and a mock listener, then register the listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // Act 1: fire a status and verify the listener receives it
        Status firstStatus = new ErrorStatus("first message", this);
        manager.add(firstStatus);
        Mockito.verify(listener).addStatusEvent(firstStatus);

        // Reset mock to isolate interactions after removal
        Mockito.reset(listener);

        // Act 2: remove the listener and fire another status
        manager.remove(listener);
        Status secondStatus = new ErrorStatus("second message", this);
        manager.add(secondStatus);

        // Assert: the removed listener must not receive the second status
        Mockito.verifyNoInteractions(listener);

        // Additional sanity check: removing a listener that is not registered should not fail
        StatusListener anotherListener = Mockito.mock(StatusListener.class);
        // not added to manager – removal should be a no‑op and not throw
        manager.remove(anotherListener);
        // No interaction expected with the never‑added listener
        Mockito.verifyNoInteractions(anotherListener);
    }
}
