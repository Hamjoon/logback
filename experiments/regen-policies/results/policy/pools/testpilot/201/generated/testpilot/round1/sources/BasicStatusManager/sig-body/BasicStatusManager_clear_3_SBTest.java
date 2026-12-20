package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import static org.junit.Assert.*;

public class BasicStatusManager_clear_3_SBTest {

    @Test
    public void testClear() {
        // Arrange: create a manager and populate it with a few statuses
        BasicStatusManager manager = new BasicStatusManager();
        Status s1 = new InfoStatus("first", this);
        Status s2 = new InfoStatus("second", this);
        Status s3 = new InfoStatus("third", this);

        manager.add(s1);
        manager.add(s2);
        manager.add(s3);

        // Pre‑condition checks: the manager should contain the three statuses
        assertEquals(3, manager.getCount());
        assertEquals(3, manager.getCopyOfStatusList().size());

        CyclicBuffer<Status> tail = manager.getTailBuffer();
        assertNotNull(tail);
        assertEquals(3, tail.length());

        // Act: clear the manager
        manager.clear();

        // Assert: after clear the internal structures must be empty / reset
        assertEquals(0, manager.getCount());
        assertTrue(manager.getCopyOfStatusList().isEmpty());

        CyclicBuffer<Status> tailAfterClear = manager.getTailBuffer();
        assertNotNull(tailAfterClear);
        assertEquals(0, tailAfterClear.length());

        // Additional sanity: adding a new status after clear works as expected
        Status s4 = new InfoStatus("fourth", this);
        manager.add(s4);
        assertEquals(1, manager.getCount());
        assertEquals(1, manager.getCopyOfStatusList().size());
        assertEquals(1, manager.getTailBuffer().length());
        assertSame(s4, manager.getCopyOfStatusList().get(0));
    }
}
