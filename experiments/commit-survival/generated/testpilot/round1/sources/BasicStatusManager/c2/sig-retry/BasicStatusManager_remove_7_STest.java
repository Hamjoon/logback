package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

public class BasicStatusManager_remove_7_STest {

    @Test
    public void testRemove() {
        // Arrange: create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // Act & Assert: first status must be delivered to the listener
        InfoStatus first = new InfoStatus("first message", null);
        manager.add(first);
        Mockito.verify(listener).addStatusEvent(first);

        // Act: remove the listener
        manager.remove(listener);
        // Removing again should be a no‑op and must not throw
        manager.remove(listener);

        // Reset mock to forget the previous interaction
        Mockito.reset(listener);

        // Act: add a second status after removal
        WarnStatus second = new WarnStatus("second message", null);
        manager.add(second);

        // Assert: the listener must not receive the second status
        Mockito.verify(listener, Mockito.never()).addStatusEvent(Mockito.any());
    }
}
