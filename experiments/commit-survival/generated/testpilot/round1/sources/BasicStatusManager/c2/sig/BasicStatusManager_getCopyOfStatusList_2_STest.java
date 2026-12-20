package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getCopyOfStatusList_2_STest {

    @Test
    public void testGetCopyOfStatusList() {
        // Arrange: create a manager and add a couple of statuses
        BasicStatusManager manager = new BasicStatusManager();
        Status status1 = new InfoStatus("first message", this);
        Status status2 = new InfoStatus("second message", this);
        manager.add(status1);
        manager.add(status2);

        // Act: obtain a copy of the internal status list
        List<Status> copy = manager.getCopyOfStatusList();

        // Assert: the copy reflects the added statuses
        assertEquals("Copy should contain exactly two elements", 2, copy.size());
        assertTrue("Copy should contain status1", copy.contains(status1));
        assertTrue("Copy should contain status2", copy.contains(status2));

        // Modify the returned list and verify that the manager's internal list is unaffected
        copy.remove(status1);
        assertEquals("Internal list should still contain two elements after external modification",
                2, manager.getCopyOfStatusList().size());

        // Ensure that each call returns a new list instance (i.e., not the same reference)
        List<Status> anotherCopy = manager.getCopyOfStatusList();
        assertNotSame("Each call should return a new list instance", copy, anotherCopy);
    }
}
