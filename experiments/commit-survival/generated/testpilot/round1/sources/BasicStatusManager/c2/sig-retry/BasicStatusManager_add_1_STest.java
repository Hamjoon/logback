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
import java.util.List;

/**
 * Test for {@link BasicStatusManager#add(Status)}.
 */
public class BasicStatusManager_add_1_STest {

    @Test
    public void testAdd() {
        // Arrange: create a manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        manager.add(mockListener);

        // Act: add a status
        Status status = new InfoStatus("test message", this);
        manager.add(status);

        // Assert: the status list contains the added status
        List<Status> copy = manager.getCopyOfStatusList();
        assertNotNull("Status list copy should not be null", copy);
        assertEquals("Status list should contain exactly one element", 1, copy.size());
        assertSame("The stored status should be the one we added", status, copy.get(0));

        // Verify that the listener was notified exactly once with the same status
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(status);
    }
}
