package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link BasicStatusManager#clear()}.
 */
public class BasicStatusManager_clear_3_SBTest {

    @Test
    public void testClear() {
        // Arrange: create manager and populate it with a few statuses
        BasicStatusManager manager = new BasicStatusManager();
        Status s1 = new Status(Status.ERROR, "first error", null);
        Status s2 = new Status(Status.WARN, "a warning", null);
        manager.add(s1);
        manager.add(s2);

        // Pre‑condition checks: manager should contain the added statuses
        assertTrue("count should be > 0 before clear", manager.getCount() > 0);
        assertFalse("status list should not be empty before clear", manager.getCopyOfStatusList().isEmpty());

        // Act: clear the manager
        manager.clear();

        // Assert: internal structures are emptied
        assertEquals("count must be zero after clear", 0, manager.getCount());
        assertTrue("status list must be empty after clear", manager.getCopyOfStatusList().isEmpty());

        // Additional check: manager should accept new statuses after being cleared
        Status s3 = new Status(Status.INFO, "info after clear", null);
        manager.add(s3);
        assertEquals("count should be 1 after adding a new status", 1, manager.getCount());
        assertEquals("status list size should be 1 after adding a new status", 1, manager.getCopyOfStatusList().size());
        assertSame("the stored status should be the one we added", s3, manager.getCopyOfStatusList().get(0));
    }
}
