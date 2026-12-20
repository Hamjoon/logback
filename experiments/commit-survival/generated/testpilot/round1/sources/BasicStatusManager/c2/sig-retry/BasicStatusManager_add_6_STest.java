package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link BasicStatusManager#add(StatusListener)}.
 */
public class BasicStatusManager_add_6_STest {

    @Test
    public void testAdd() {
        // Arrange: create a manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);

        // Act: add the listener for the first time
        boolean firstAddResult = manager.add(listener);
        // Add the same listener a second time
        boolean secondAddResult = manager.add(listener);

        // Assert: the first addition should succeed, the second should be rejected
        assertTrue("First addition of listener should return true", firstAddResult);
        assertFalse("Second addition of the same listener should return false", secondAddResult);

        // Act: push a status through the manager
        Status status = new InfoStatus("test message", manager);
        manager.add(status);

        // Assert: the listener should have received exactly one notification
        Mockito.verify(listener, Mockito.times(1)).addStatusEvent(status);
    }
}
