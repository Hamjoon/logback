package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Test for {@link BasicStatusManager#add(Status)}.
 */
public class BasicStatusManager_add_1_STest {

    @Test
    public void testAdd() {
        // Arrange: create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener mockListener = Mockito.mock(StatusListener.class);
        manager.add(mockListener);   // Fixed: use the correct method to register a listener

        // Create a concrete Status instance
        Status status = new InfoStatus("test message", this);

        // Act: add the status
        manager.add(status);

        // Assert: the status is stored in the manager's list
        assertThat(manager.getCopyOfStatusList(), hasSize(1));
        assertThat(manager.getCopyOfStatusList().get(0), sameInstance(status));

        // Assert: the listener was notified exactly once with the same status
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(status);
        Mockito.verifyNoMoreInteractions(mockListener);
    }
}
