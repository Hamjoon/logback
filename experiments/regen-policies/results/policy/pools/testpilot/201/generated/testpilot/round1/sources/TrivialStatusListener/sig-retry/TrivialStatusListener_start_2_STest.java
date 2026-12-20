package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

public class TrivialStatusListener_start_2_STest {

    @Test
    public void testStart() throws Exception {
        // create the listener
        TrivialStatusListener listener = new TrivialStatusListener();

        // before start it must not be started
        assertFalse(((LifeCycle) listener).isStarted());

        // invoke start()
        listener.start();

        // after start it must report started
        assertTrue(((LifeCycle) listener).isStarted());

        // verify that the listener can accept a Status after being started
        Status mockStatus = Mockito.mock(Status.class);
        // TrivialStatusListener implements StatusListener, the method is addStatusEvent(...)
        listener.addStatusEvent(mockStatus);

        // the listener keeps the received statuses in a private List<Status> field called "statusList"
        Field statusListField = TrivialStatusListener.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) statusListField.get(listener);

        // the list should contain the mock status we added
        assertThat(statusList, hasItem(mockStatus));
    }
}
