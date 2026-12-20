package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getEffectiveLevel_6_SBTest {

    /**
     * Simple concrete implementation of {@link StatusBase} used only for testing.
     */
    private static class TestStatus extends StatusBase {
        TestStatus(int level, String message) {
            // The current Logback API requires an origin object (can be null) in the constructor.
            super(level, message, null);
        }

        @Override
        public String getMessage() {
            return super.getMessage();
        }

        @Override
        public int getLevel() {
            return super.getLevel();
        }
    }

    @Test
    public void testGetEffectiveLevel() {
        // 1) No children – the effective level must be the object's own level.
        TestStatus parent = new TestStatus(Status.ERROR, "parent");
        assertEquals("Effective level should be the parent's level when no children are present",
                Status.ERROR, parent.getEffectiveLevel());

        // 2) Children with lower or equal levels – the highest level among parent and children is returned.
        parent = new TestStatus(Status.INFO, "parent");
        parent.add(new TestStatus(Status.WARN, "child-warn"));
        parent.add(new TestStatus(Status.INFO, "child-info"));
        assertEquals("Effective level should be the maximum of parent and its children (WARN)",
                Status.WARN, parent.getEffectiveLevel());

        // 3) A child with a higher level than the parent – the child's level dominates.
        parent = new TestStatus(Status.WARN, "parent");
        parent.add(new TestStatus(Status.ERROR, "child-error"));
        assertEquals("Effective level should reflect the highest child level (ERROR)",
                Status.ERROR, parent.getEffectiveLevel());
    }
}
