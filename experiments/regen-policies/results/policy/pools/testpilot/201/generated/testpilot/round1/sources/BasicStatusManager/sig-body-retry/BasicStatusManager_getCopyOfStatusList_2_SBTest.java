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

        // Assert: the copy contains exactly the three original statuses
        assertEquals("Combined list should contain 3 elements (the main list only)", 3, copy.size());

        // The elements must be the original statuses in insertion order
        assertSame(s1, copy.get(0));
        assertSame(s2, copy.get(1));
        assertSame(s3, copy.get(2));

        // The returned list must be a copy – mutating it must not affect the manager
        copy.remove(0);
        List<Status> copyAfterMutation = manager.getCopyOfStatusList();
        assertEquals("Manager's list should remain unchanged after external mutation", 3, copyAfterMutation.size());
        assertSame(s1, copyAfterMutation.get(0)); // first element should still be s1
    }
}
