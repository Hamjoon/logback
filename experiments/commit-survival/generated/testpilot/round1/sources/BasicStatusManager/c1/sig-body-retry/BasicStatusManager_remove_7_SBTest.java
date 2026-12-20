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
 * Tests the {@code remove(StatusListener)} method of {@link BasicStatusManager}.
 */
public class BasicStatusManager_remove_7_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);

        // Act: add the listener, fire a status, then remove the listener
        manager.add(listener);
        Status firstStatus = new InfoStatus("first", manager);
        manager.add(firstStatus);

        // Assert: the listener should have received the first status
        Mockito.verify(listener, Mockito.times(1)).addStatusEvent(firstStatus);

        // Remove the listener
        manager.remove(listener);

        // Fire a second status after removal
        Status secondStatus = new InfoStatus("second", manager);
        manager.add(secondStatus);

        // Verify that the listener was NOT notified of the second status
        // (total invocations should still be exactly one)
        Mockito.verify(listener, Mockito.times(1)).addStatusEvent(Mockito.any(Status.class));
    }
}
