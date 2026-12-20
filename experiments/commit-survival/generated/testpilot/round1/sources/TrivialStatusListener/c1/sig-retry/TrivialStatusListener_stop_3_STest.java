package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class TrivialStatusListener_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // Arrange: create and start the listener
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Act: stop the listener
        listener.stop();

        // Assert: the listener reports it is no longer started
        assertFalse("Listener should report not started after stop()", listener.isStarted());

        // --------------------------------------------------------------------
        // The original test tried to call listener.getStatusList(), which does
        // not exist.  TrivialStatusListener keeps its statuses in a private
        // field named "statusList".  We use reflection to read that field so
        // the test can still verify that no new status is recorded after the
        // listener has been stopped.
        // --------------------------------------------------------------------
        Field statusListField = TrivialStatusListener.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) statusListField.get(listener);

        int sizeBefore = statusList.size();

        // Act: try to add a status after the listener has been stopped
        Status mockStatus = Mockito.mock(Status.class);
        listener.addStatusEvent(mockStatus);

        // Assert: the status list size must remain unchanged after stop()
        assertEquals("Status list size must remain unchanged after stop()", sizeBefore,
                statusList.size());
    }
}
