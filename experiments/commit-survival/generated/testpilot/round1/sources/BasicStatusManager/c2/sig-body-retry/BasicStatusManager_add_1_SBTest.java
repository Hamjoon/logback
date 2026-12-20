package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class BasicStatusManager_add_1_SBTest {

    @Test
    public void testAdd() throws Exception {
        // create manager and a mock listener
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener = Mockito.mock(StatusListener.class);
        manager.add(listener);

        // create a status instance
        Status status = new InfoStatus("test-message", this);

        // invoke the method under test
        manager.add(status);

        // 1) verify that the listener was notified (fireStatusAddEvent)
        // the method in StatusListener is addStatusEvent(Status)
        Mockito.verify(listener).addStatusEvent(status);

        // 2) verify that the internal count was incremented
        // BasicStatusManager exposes getCount()
        assertEquals("Count should be 1 after a single add", 1, manager.getCount());

        // 3) verify that the manager's level reflects the added status level
        // BasicStatusManager exposes getLevel()
        assertEquals("Level should be updated to the status level",
                status.getLevel(), manager.getLevel());

        // 4) verify that the status is stored in the header list (statusList)
        List<Status> copy = manager.getCopyOfStatusList();
        assertTrue("Header list should contain the added status", copy.contains(status));

        // 5) verify that the status was NOT placed in the tail buffer (since we are below MAX_HEADER_COUNT)
        // Access the private tailBuffer via reflection
        java.lang.reflect.Field tailBufferField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailBufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tailBuffer = (CyclicBuffer<Status>) tailBufferField.get(manager);

        // The tail buffer is lazily created only after the header limit is exceeded.
        // Therefore it should be null (or empty) at this point.
        if (tailBuffer == null) {
            // expected – nothing to assert further
        } else {
            assertEquals("Tail buffer should be empty when count <= MAX_HEADER_COUNT",
                    0, tailBuffer.length());
        }
    }
}
