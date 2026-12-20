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
        // Arrange: create the manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        manager.add(mockListener);

        // Create a concrete Status instance
        Status status = new InfoStatus("test message", manager);

        // Act: add the status to the manager
        manager.add(status);

        // Assert: the listener should have been notified exactly once with the same status
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(status);

        // Assert: the manager's internal status list should contain the added status
        List<Status> statusList = manager.getCopyOfStatusList();
        assertNotNull("Status list should not be null", statusList);
        assertEquals("Status list should contain exactly one element", 1, statusList.size());
        assertSame("The stored status should be the same instance that was added", status, statusList.get(0));

        // Additionally, verify that the cyclic buffer also holds the status (indirectly via getCopyOfStatusList)
        // The BasicStatusManager implementation copies the buffer contents into the list returned,
        // so the above checks are sufficient.
    }
}
