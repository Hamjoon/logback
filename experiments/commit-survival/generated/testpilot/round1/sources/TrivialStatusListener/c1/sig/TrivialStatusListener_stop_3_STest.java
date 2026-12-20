package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class TrivialStatusListener_stop_3_STest {

    @Test
    public void testStop() {
        // Arrange: create and start the listener
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Act: stop the listener
        listener.stop();

        // Assert: the listener reports it is no longer started
        assertFalse("Listener should report not started after stop()", listener.isStarted());

        // Assert: after being stopped it must ignore further status events
        int sizeBefore = listener.getStatusList().size();
        Status mockStatus = Mockito.mock(Status.class);
        listener.addStatusEvent(mockStatus);
        assertEquals("Status list size must remain unchanged after stop()", sizeBefore,
                listener.getStatusList().size());
    }
}
