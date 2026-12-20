package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class BasicStatusManager_clear_3_SBTest {

    @Test
    public void testClear() {
        // Arrange – create a manager and populate it with a few statuses
        BasicStatusManager manager = new BasicStatusManager();

        Status status1 = new StatusBase(Status.ERROR, "first error", this);
        Status status2 = new StatusBase(Status.WARN, "a warning", this);
        manager.add(status1);
        manager.add(status2);

        // Pre‑condition checks: the manager should contain the two statuses
        assertEquals("count before clear", 2, manager.getCount());
        assertEquals("status list size before clear", 2, manager.getCopyOfStatusList().size());

        // The tail buffer should also contain the two entries
        CyclicBuffer<Status> tail = manager.getTailBuffer();
        assertEquals("tail buffer length before clear", 2, tail.getLength());

        // Act – clear the manager
        manager.clear();

        // Assert – everything should be reset
        assertEquals("count after clear", 0, manager.getCount());
        assertTrue("status list should be empty after clear", manager.getCopyOfStatusList().isEmpty());
        assertEquals("tail buffer length after clear", 0, tail.getLength());
    }
}
