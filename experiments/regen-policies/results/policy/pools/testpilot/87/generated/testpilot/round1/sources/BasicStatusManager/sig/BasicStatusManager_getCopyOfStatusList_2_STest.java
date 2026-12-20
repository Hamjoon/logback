package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link BasicStatusManager#getCopyOfStatusList()}.
 */
public class BasicStatusManager_getCopyOfStatusList_2_STest {

    @Test
    public void testGetCopyOfStatusList() {
        // Arrange: create a manager and add a couple of statuses
        BasicStatusManager manager = new BasicStatusManager();
        Status status1 = new InfoStatus("first message", manager);
        Status status2 = new InfoStatus("second message", manager);
        manager.add(status1);
        manager.add(status2);

        // Act: obtain a copy of the internal status list
        List<Status> copy1 = manager.getCopyOfStatusList();

        // Assert: the copy contains the two statuses in insertion order
        assertEquals("Copy should contain exactly two elements", 2, copy1.size());
        assertSame("First element should be the first status added", status1, copy1.get(0));
        assertSame("Second element should be the second status added", status2, copy1.get(1));

        // Act: modify the returned list
        copy1.clear();

        // Assert: the manager's internal list must remain unchanged
        List<Status> copy2 = manager.getCopyOfStatusList();
        assertEquals("Internal list should still contain two elements after external clear", 2, copy2.size());
        assertSame("First element after clear should still be the first status added", status1, copy2.get(0));
        assertSame("Second element after clear should still be the second status added", status2, copy2.get(1));

        // Additionally verify that each call returns a new list instance
        List<Status> copy3 = manager.getCopyOfStatusList();
        assertNotSame("Each call should return a distinct list instance", copy2, copy3);
    }
}
