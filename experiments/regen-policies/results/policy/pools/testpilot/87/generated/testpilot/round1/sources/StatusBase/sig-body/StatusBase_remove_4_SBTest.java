package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_remove_4_SBTest {

    /**
     * Simple concrete implementation of {@link StatusBase} used only for testing.
     */
    private static class TestStatus extends StatusBase {
        TestStatus(int level, String message, Object origin) {
            super(level, message, origin);
        }
    }

    @Test
    public void testRemove() {
        // -----------------------------------------------------------------
        // 1. Removing from a StatusBase that has no children should return false
        // -----------------------------------------------------------------
        TestStatus parentWithoutChildren = new TestStatus(0, "parentWithoutChildren", this);
        TestStatus someStatus = new TestStatus(0, "someStatus", this);
        assertFalse("remove should return false when children list is null",
                parentWithoutChildren.remove(someStatus));

        // -----------------------------------------------------------------
        // 2. Adding a child and then removing it should return true and the child
        //    should no longer be present.
        // -----------------------------------------------------------------
        TestStatus parent = new TestStatus(0, "parent", this);
        TestStatus child = new TestStatus(0, "child", this);

        // add the child – this creates the internal children list
        parent.add(child);

        // first removal succeeds
        assertTrue("remove should return true when the child is present", parent.remove(child));

        // a second removal must fail because the child has already been removed
        assertFalse("remove should return false when the child is no longer present",
                parent.remove(child));
    }
}
