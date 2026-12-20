package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class BasicStatusManager_getCopyOfStatusList_2_SBTest {

    @Test
    public void testGetCopyOfStatusList() {
        // Arrange: create a manager and add a few statuses
        BasicStatusManager manager = new BasicStatusManager();

        Status s1 = new InfoStatus("first", this);
        Status s2 = new InfoStatus("second", this);
        Status s3 = new InfoStatus("third", this);

        manager.add(s1);
        manager.add(s2);
        manager.add(s3);

        // Act: obtain a copy of the combined status list
        List<Status> copy = manager.getCopyOfStatusList();

        // Assert: the copy contains the three original statuses *twice*
        // (once from the main list and once from the tail buffer)
        assertEquals("Combined list should contain 6 elements (3 + 3)", 6, copy.size());

        // The first three elements must be the original statuses in insertion order
        assertSame(s1, copy.get(0));
        assertSame(s2, copy.get(1));
        assertSame(s3, copy.get(2));

        // The last three elements must be the same objects from the tail buffer
        assertSame(s1, copy.get(3));
        assertSame(s2, copy.get(4));
        assertSame(s3, copy.get(5));

        // The returned list must be a copy – mutating it must not affect the manager
        copy.remove(0);
        List<Status> copyAfterMutation = manager.getCopyOfStatusList();
        assertEquals("Manager's list should remain unchanged after external mutation", 6, copyAfterMutation.size());
        assertSame(s1, copyAfterMutation.get(0)); // first element should still be s1
    }
}
