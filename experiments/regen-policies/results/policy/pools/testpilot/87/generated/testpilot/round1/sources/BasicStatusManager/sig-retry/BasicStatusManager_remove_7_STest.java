package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#remove(StatusListener)}.
 */
public class BasicStatusManager_remove_7_STest {

    @Test
    public void testRemove() {
        // Arrange: create manager and a mock listener, then register it
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // Act 1: add a status and verify the listener receives it
        Status firstStatus = new InfoStatus("first", this);
        manager.add(firstStatus);
        Mockito.verify(listener, Mockito.times(1)).addStatusEvent(firstStatus);

        // Act 2: remove the listener
        manager.remove(listener);

        // Act 3: add another status – the removed listener must NOT be notified
        Status secondStatus = new InfoStatus("second", this);
        manager.add(secondStatus);
        Mockito.verify(listener, Mockito.never()).addStatusEvent(secondStatus);

        // Verify no further interactions occurred beyond the first notification
        Mockito.verifyNoMoreInteractions(listener);

        // Additional sanity check: removing the same listener again must be a no‑op and not throw
        manager.remove(listener);
        // Adding a third status should still not reach the listener
        Status thirdStatus = new InfoStatus("third", this);
        manager.add(thirdStatus);
        Mockito.verify(listener, Mockito.never()).addStatusEvent(thirdStatus);
    }
}
