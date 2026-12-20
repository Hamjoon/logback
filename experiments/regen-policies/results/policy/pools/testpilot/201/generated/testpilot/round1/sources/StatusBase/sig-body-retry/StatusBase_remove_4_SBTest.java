package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link StatusBase#remove(Status)}.
 */
public class StatusBase_remove_4_SBTest {

    /**
     * Minimal concrete implementation of {@link StatusBase} for testing.
     */
    private static class TestStatus extends StatusBase {
        private final String message;
        private final int level;

        TestStatus(String message, int level) {
            // StatusBase does not have a no‑arg constructor; we must supply the
            // required arguments (level, message and origin).  The origin can be
            // any object – we use a simple string.
            super(level, message, "TestOrigin");
            this.message = message;
            this.level = level;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public String getOrigin() {
            return "TestOrigin";
        }
    }

    @Test
    public void testRemove() {
        // Parent status with no children yet – childrenList is still null.
        TestStatus parent = new TestStatus("parent", Status.ERROR);
        TestStatus child1 = new TestStatus("child1", Status.INFO);

        // Removing when childrenList is null must return false.
        assertFalse("Removing from a parent with no children should return false",
                parent.remove(child1));

        // Add a child and then remove it – should succeed.
        parent.add(child1);
        assertTrue("Removing an existing child should return true", parent.remove(child1));

        // After removal the child must no longer be present.
        // getStatusList() is public; getCopyOfStatusList() may be protected in some
        // versions of Logback, so we use the public accessor.
        List<Status> remaining = parent.getStatusList();
        assertFalse("Child should not be present after successful removal", remaining.contains(child1));

        // Attempt to remove a status that was never added – should return false.
        TestStatus child2 = new TestStatus("child2", Status.WARN);
        assertFalse("Removing a non‑existent child should return false", parent.remove(child2));
    }
}
