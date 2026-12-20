package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link BasicStatusManager#add(Status)}.
 */
public class BasicStatusManager_add_1_SDTest {

    @Test
    public void testAdd() {
        // Arrange: create manager and a mock listener, then register the listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // Create a mock Status instance to be added
        Status status = Mockito.mock(Status.class);

        // Act: add the status to the manager
        manager.add(status);

        // Assert: the listener must have been notified exactly once with the same status
        Mockito.verify(listener, Mockito.times(1)).addStatusEvent(status);

        // Assert: the status must be stored in the manager's internal buffer
        assertEquals("Exactly one status should be stored", 1, manager.getCopyOfStatusList().size());
        assertSame("The stored status should be the same instance that was added",
                status, manager.getCopyOfStatusList().get(0));
    }
}
