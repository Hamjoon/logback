package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link StatusBase#remove(Status)}.
 */
public class StatusBase_remove_4_SBTest {

    /**
     * Simple concrete implementation of {@link StatusBase} that allows us to set
     * level and message via the protected constructor.
     */
    private static class SimpleStatus extends StatusBase {
        SimpleStatus(int level, String message) {
            // The third argument is the origin; we don't need one for the test.
            super(level, message, null);
        }
    }

    @Test
    public void testRemove() {
        // --------------------------------------------------------------------
        // 1. When the internal children list is null, remove must return false.
        // --------------------------------------------------------------------
        SimpleStatus parent = new SimpleStatus(StatusBase.INFO, "parent");
        SimpleStatus unrelated = new SimpleStatus(StatusBase.WARN, "unrelated");
        assertFalse("remove should return false when children list is null",
                parent.remove(unrelated));

        // --------------------------------------------------------------------
        // 2. When a child is present, remove must return true and actually delete it.
        // --------------------------------------------------------------------
        SimpleStatus child = new SimpleStatus(StatusBase.ERROR, "child");
        parent.add(child);                       // populate the children list
        assertTrue("remove should return true for an existing child",
                parent.remove(child));

        // Verify that the child is no longer in the list.
        List<Status> remaining = parent.getCopyOfStatusList();
        assertTrue("children list should be empty after removal", remaining.isEmpty());
    }
}
