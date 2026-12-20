package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link BasicStatusManager#add(Status)}.
 */
public class BasicStatusManager_add_1_SDTest {

    @Test
    public void testAdd() {
        // Arrange: create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        manager.add(mockListener);

        // Create a concrete Status instance
        Status status = new InfoStatus("test message", this);

        // Act: add the status to the manager
        manager.add(status);

        // Assert: the listener should have been notified exactly once with the same status
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(status);

        // Assert: the status should be stored inside the manager's cyclic buffer
        assertThat(manager.getCopyOfStatusList(), Matchers.hasItem(status));
    }
}
