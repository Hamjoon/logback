package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#add(Status)}.
 */
public class BasicStatusManager_add_1_STest {

    @Test
    public void testAdd() {
        // Arrange: create the manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener); // register the listener

        // Create a mock Status instance
        Status status = Mockito.mock(Status.class);

        // Act: add the status to the manager
        manager.add(status);

        // Assert: the listener must have been notified exactly once with the same status
        Mockito.verify(listener, Mockito.times(1)).addStatusEvent(status);

        // Assert: the internal status buffer must contain the added status
        // BasicStatusManager provides a copy of the internal list via getCopyOfStatusList()
        assertThat(manager.getCopyOfStatusList(), hasSize(1));
        assertThat(manager.getCopyOfStatusList().get(0), sameInstance(status));
    }
}
