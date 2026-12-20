package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class BasicStatusManager_add_1_SBDTest {

    @Test
    public void testAdd() throws Exception {
        // create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // first status – verify listener is notified and stored in the header list
        Status s1 = new InfoStatus("first info", this);
        manager.add(s1);
        // StatusListener uses addStatusEvent(Status) to receive a status
        Mockito.verify(listener).addStatusEvent(s1);
        List<Status> header = manager.getCopyOfStatusList();
        assertEquals(1, header.size());
        assertSame(s1, header.get(0));

        // add enough statuses to exceed the internal MAX_HEADER_COUNT (the default is 5)
        // after this loop we will have 6 statuses total (1 already added + 5 new)
        for (int i = 2; i <= 6; i++) {
            manager.add(new InfoStatus("info " + i, this));
        }

        // header list must be capped at MAX_HEADER_COUNT (5)
        header = manager.getCopyOfStatusList();
        assertEquals(5, header.size());

        // the overflow should be stored in the tail buffer
        Field tailField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tail = (CyclicBuffer<Status>) tailField.get(manager);
        assertNotNull(tail);
        // we added 6 statuses, 5 are in the header, so exactly 1 should be in the tail
        assertEquals(1, tail.length());

        // add an error status and verify that the manager's level is updated to the highest level
        Status error = new ErrorStatus("something went wrong", this);
        manager.add(error);
        assertEquals(error.getLevel(), manager.getLevel());

        // the listener must have received the error status as well
        Mockito.verify(listener).addStatusEvent(error);
    }
}
