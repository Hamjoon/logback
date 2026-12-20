package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_remove_4_STest {

    @Test
    public void testRemove() {
        // Use a concrete subclass of StatusBase (InfoStatus) for testing
        InfoStatus parent = new InfoStatus(this, "parent");
        InfoStatus child = new InfoStatus(this, "child");

        // Initially the parent should have no children
        assertEquals("Parent should start with no children", 0, parent.getCopyOfStatusList().size());

        // Add the child and verify it is present
        parent.add(child);
        assertEquals("Parent should contain one child after add", 1, parent.getCopyOfStatusList().size());
        assertTrue("Child must be present after add", parent.getCopyOfStatusList().contains(child));

        // Remove the child and verify the operation succeeded
        boolean removed = parent.remove(child);
        assertTrue("remove should return true for an existing child", removed);
        assertEquals("Parent should have no children after removal", 0, parent.getCopyOfStatusList().size());
        assertFalse("Child must no longer be present after removal", parent.getCopyOfStatusList().contains(child));

        // Attempt to remove a status that is not present and verify false is returned
        InfoStatus notPresent = new InfoStatus(this, "notPresent");
        boolean notRemoved = parent.remove(notPresent);
        assertFalse("remove should return false when the status is not present", notRemoved);
    }
}
