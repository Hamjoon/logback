package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class TrivialStatusListener_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // Arrange: create the listener and start it
        TrivialStatusListener listener = new TrivialStatusListener();
        if (listener instanceof LifeCycle) {
            ((LifeCycle) listener).start();
        }

        // Add a status event and verify it is recorded
        Status mockStatus = Mockito.mock(Status.class);
        listener.addStatusEvent(mockStatus);

        // Use the public accessor to obtain the internal list that stores the statuses
        List<Status> statusList = listener.getStatusList();
        assertEquals("Status should be recorded before stop()", 1, statusList.size());

        // Act: stop the listener
        if (listener instanceof LifeCycle) {
            ((LifeCycle) listener).stop();
        } else {
            listener.stop();
        }

        // Assert: the internal list should be cleared
        assertEquals("Status list should be cleared after stop()", 0, statusList.size());

        // Assert: the listener should report it is not started
        if (listener instanceof LifeCycle) {
            assertFalse("Listener should not be started after stop()", ((LifeCycle) listener).isStarted());
        }
    }
}
