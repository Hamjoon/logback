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
        // Arrange: create manager and three distinct status objects
        BasicStatusManager manager = new BasicStatusManager();
        Status s1 = new InfoStatus("first", this);
        Status s2 = new InfoStatus("second", this);
        Status s3 = new InfoStatus("third", this);

        // Act: add the statuses to the manager
        manager.add(s1);
        manager.add(s2);
        manager.add(s3);

        // Retrieve the combined copy
        List<Status> copy = manager.getCopyOfStatusList();

        // Assert: the list should contain statusList (3) + tailBuffer (3) = 6 elements
        assertEquals("Combined list should have 6 elements (3 original + 3 tail)", 6, copy.size());

        // The first three entries must be the original statuses in insertion order
        assertSame("First element should be s1", s1, copy.get(0));
        assertSame("Second element should be s2", s2, copy.get(1));
        assertSame("Third element should be s3", s3, copy.get(2));

        // The next three entries must be the same objects from the tail buffer, preserving order
        assertSame("Fourth element (tail) should be s1", s1, copy.get(3));
        assertSame("Fifth element (tail) should be s2", s2, copy.get(4));
        assertSame("Sixth element (tail) should be s3", s3, copy.get(5));

        // Verify that the returned list is a copy – mutating it does not affect the manager
        copy.remove(0);
        List<Status> copyAfterMutation = manager.getCopyOfStatusList();
        assertEquals("Manager's copy should remain unchanged after external mutation", 6, copyAfterMutation.size());
        assertSame("First element after re‑fetch should still be s1", s1, copyAfterMutation.get(0));
    }
}
