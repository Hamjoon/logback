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
        // Arrange: create a manager and add a status
        BasicStatusManager manager = new BasicStatusManager();
        Status first = new InfoStatus("first message", this);
        manager.add(first);

        // Act: obtain a copy of the internal list
        List<Status> copy1 = manager.getCopyOfStatusList();

        // Assert: the copy contains the added status and is a separate list instance
        assertNotNull(copy1);
        assertThat(copy1, Matchers.hasSize(1));
        assertSame(first, copy1.get(0));
        assertNotSame(copy1, manager.getCopyOfStatusList()); // each call returns a new list

        // Mutate the returned list and verify the manager's internal list is unaffected
        copy1.clear();
        List<Status> copyAfterClear = manager.getCopyOfStatusList();
        assertThat(copyAfterClear, Matchers.hasSize(1));
        assertSame(first, copyAfterClear.get(0));

        // Add another status after the first copy was taken
        Status second = new InfoStatus("second message", this);
        manager.add(second);

        // The previously obtained copy must remain unchanged
        assertThat(copyAfterClear, Matchers.hasSize(1));
        assertSame(first, copyAfterClear.get(0));

        // A new copy reflects both statuses
        List<Status> copy2 = manager.getCopyOfStatusList();
        assertThat(copy2, Matchers.hasSize(2));
        assertTrue(copy2.contains(first));
        assertTrue(copy2.contains(second));
    }
}
