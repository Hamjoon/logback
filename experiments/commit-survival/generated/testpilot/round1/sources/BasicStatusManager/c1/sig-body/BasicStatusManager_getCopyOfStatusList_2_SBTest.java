package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link BasicStatusManager#getCopyOfStatusList()}.
 */
public class BasicStatusManager_getCopyOfStatusList_2_SBTest {

    @Test
    public void testGetCopyOfStatusList() {
        // Arrange: create a manager and add a couple of statuses
        BasicStatusManager manager = new BasicStatusManager();
        Status first = new InfoStatus("first message", this);
        Status second = new InfoStatus("second message", this);
        manager.add(first);
        manager.add(second);

        // Act: obtain a copy of the status list
        List<Status> copy = manager.getCopyOfStatusList();

        // Assert: the copy contains exactly the added statuses in order
        assertEquals("Copy should contain two elements", 2, copy.size());
        assertThat("Copy should preserve insertion order", copy, Matchers.contains(first, second));

        // The returned list must be a new instance each time
        List<Status> secondCopy = manager.getCopyOfStatusList();
        assertNotSame("Each call should return a new list instance", copy, secondCopy);

        // Modifying the returned list must not affect the manager's internal state
        copy.clear();
        List<Status> afterClear = manager.getCopyOfStatusList();
        assertEquals("Internal state must remain unchanged after external modification", 2, afterClear.size());
        assertThat("Internal list should still contain the original statuses", afterClear,
                Matchers.contains(first, second));
    }
}
