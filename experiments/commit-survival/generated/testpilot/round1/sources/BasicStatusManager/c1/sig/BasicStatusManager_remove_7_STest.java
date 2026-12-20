package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class BasicStatusManager_remove_7_STest {

    @Test
    public void testRemove() {
        // Arrange: create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // Act: add a status – listener should receive it
        manager.add(new InfoStatus("first", this));
        Mockito.verify(listener, Mockito.times(1)).addStatusEvent(Mockito.any(Status.class));

        // Act: remove the listener
        manager.remove(listener);

        // Act: add another status – listener must NOT receive it
        manager.add(new InfoStatus("second", this));

        // Assert: listener was still called only once in total
        Mockito.verify(listener, Mockito.times(1)).addStatusEvent(Mockito.any(Status.class));
        Mockito.verifyNoMoreInteractions(listener);
    }
}
