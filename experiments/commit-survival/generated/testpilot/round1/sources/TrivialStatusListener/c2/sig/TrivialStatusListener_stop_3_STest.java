package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class TrivialStatusListener_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // create the listener and start it
        TrivialStatusListener listener = new TrivialStatusListener();
        assertFalse("Listener should be stopped initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // add a status while started – it should be recorded
        Status firstStatus = Mockito.mock(Status.class);
        listener.addStatusEvent(firstStatus);

        // obtain the internal status list via reflection
        Field listField = TrivialStatusListener.class.getDeclaredField("statusList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) listField.get(listener);
        assertEquals("One status should have been recorded", 1, statusList.size());

        // now stop the listener
        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());

        // try to add another status – it must NOT be recorded
        Status secondStatus = Mockito.mock(Status.class);
        listener.addStatusEvent(secondStatus);
        assertEquals("No additional status should be recorded after stop()", 1, statusList.size());
    }
}
