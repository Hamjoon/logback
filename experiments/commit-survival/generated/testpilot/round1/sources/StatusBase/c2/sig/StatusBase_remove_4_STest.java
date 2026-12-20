package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_remove_4_STest {

    @Test
    public void testRemove() {
        // Create a parent StatusBase and a child to be added/removed
        StatusBase parent = new StatusBase();
        StatusBase child = new StatusBase();

        // Initially the parent should have no children
        assertEquals("Parent should start with no children", 0, parent.getStatusList().size());

        // Add the child and verify it is present
        parent.add(child);
        assertEquals("Parent should contain one child after add", 1, parent.getStatusList().size());
        assertTrue("Child must be present after add", parent.getStatusList().contains(child));

        // Remove the child and verify the operation succeeded
        boolean removed = parent.remove(child);
        assertTrue("remove should return true for an existing child", removed);
        assertEquals("Parent should have no children after removal", 0, parent.getStatusList().size());
        assertFalse("Child must no longer be present after removal", parent.getStatusList().contains(child));

        // Attempt to remove a status that is not present and verify false is returned
        StatusBase notPresent = new StatusBase();
        boolean notRemoved = parent.remove(notPresent);
        assertFalse("remove should return false when the status is not present", notRemoved);
    }
}
