package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusImpl;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#clear()}.
 */
public class BasicStatusManager_clear_3_SBTest {

    @Test
    public void testClear() {
        // Arrange: create manager and populate it with a few statuses
        BasicStatusManager manager = new BasicStatusManager();
        Status s1 = new StatusImpl(Status.ERROR, "first error", null);
        Status s2 = new StatusImpl(Status.WARN, "a warning", null);
        manager.add(s1);
        manager.add(s2);

        // Pre‑condition checks: manager should contain the added statuses
        assertTrue("count should be > 0 before clear", manager.getCount() > 0);
        assertFalse("status list should not be empty before clear", manager.getCopyOfStatusList().isEmpty());
        CyclicBuffer<Status> tail = manager.getTailBuffer();
        assertTrue("tail buffer should contain elements before clear", tail.length() > 0);

        // Act: clear the manager
        manager.clear();

        // Assert: internal structures are emptied
        assertEquals("count must be zero after clear", 0, manager.getCount());
        assertTrue("status list must be empty after clear", manager.getCopyOfStatusList().isEmpty());
        assertEquals("tail buffer must be empty after clear", 0, tail.length());

        // Additional check: manager should accept new statuses after being cleared
        Status s3 = new StatusImpl(Status.INFO, "info after clear", null);
        manager.add(s3);
        assertEquals("count should be 1 after adding a new status", 1, manager.getCount());
        assertEquals("status list size should be 1 after adding a new status", 1, manager.getCopyOfStatusList().size());
        assertEquals("tail buffer length should be 1 after adding a new status", 1, tail.length());
        assertSame("the stored status should be the one we added", s3, manager.getCopyOfStatusList().get(0));
    }
}
