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
        // Arrange: create manager, a status and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        Status status = new InfoStatus("test message", this);
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // Act: add the status
        manager.add(status);

        // Assert: the status is stored in the manager
        assertEquals("Manager should contain exactly one status", 1, manager.getCount());
        assertThat("Stored status list should contain the added status",
                manager.getCopyOfStatusList(), Matchers.hasItem(status));

        // Assert: the listener was notified exactly once with the same status instance
        Mockito.verify(listener, Mockito.times(1)).addStatusEvent(status);
    }
}
