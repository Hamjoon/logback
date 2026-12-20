package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#remove(StatusListener)}.
 */
public class BasicStatusManager_remove_7_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener mockListener = Mockito.mock(StatusListener.class);

        // Add the listener and verify it receives a status
        manager.add(mockListener);
        Status firstStatus = new InfoStatus("first", manager);
        manager.add(firstStatus);
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(firstStatus);

        // Reset interactions on the mock to isolate the removal part
        Mockito.reset(mockListener);

        // Act: remove the listener
        manager.remove(mockListener);

        // Add another status; the removed listener should not be notified
        Status secondStatus = new InfoStatus("second", manager);
        manager.add(secondStatus);
        Mockito.verify(mockListener, Mockito.never()).addStatusEvent(Mockito.any(Status.class));
    }
}
