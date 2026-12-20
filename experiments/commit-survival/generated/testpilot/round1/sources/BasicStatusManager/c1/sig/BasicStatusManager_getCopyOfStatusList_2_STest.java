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
public class BasicStatusManager_getCopyOfStatusList_2_STest {

    @Test
    public void testGetCopyOfStatusList() {
        // Arrange: create a manager and add two distinct status objects.
        BasicStatusManager manager = new BasicStatusManager();
        InfoStatus first = new InfoStatus("first message", manager);
        InfoStatus second = new InfoStatus("second message", manager);
        manager.add(first);
        manager.add(second);

        // Act: obtain a copy of the internal status list.
        List<Status> copy1 = manager.getCopyOfStatusList();

        // Assert: the copy reflects the two added statuses in order.
        assertThat(copy1, Matchers.hasSize(2));
        assertEquals("first message", copy1.get(0).getMessage());
        assertEquals("second message", copy1.get(1).getMessage());

        // Act: modify the returned list.
        copy1.clear();

        // Assert: the manager's internal list is unchanged.
        List<Status> copy2 = manager.getCopyOfStatusList();
        assertThat(copy2, Matchers.hasSize(2));
        assertEquals("first message", copy2.get(0).getMessage());
        assertEquals("second message", copy2.get(1).getMessage());

        // Additionally verify that each call returns a new list instance.
        assertNotSame(copy1, copy2);
    }
}
