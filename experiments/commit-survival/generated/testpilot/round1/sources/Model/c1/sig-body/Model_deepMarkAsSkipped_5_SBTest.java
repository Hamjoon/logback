package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class Model_deepMarkAsSkipped_5_SBTest {

    /**
     * Simple concrete subclass of {@link Model} used for testing.
     */
    private static class TestModel extends Model {
        // No additional behavior needed; inherits markAsSkipped, deepMarkAsSkipped, etc.
    }

    @Test
    public void testDeepMarkAsSkipped() {
        // Build a small hierarchy: root -> child -> grandchild
        TestModel root = new TestModel();
        TestModel child = new TestModel();
        TestModel grandchild = new TestModel();

        // Populate the sub‑model lists
        root.getSubModels().add(child);
        child.getSubModels().add(grandchild);

        // Verify initial state (nothing is marked as skipped)
        assertFalse("Root should not be skipped initially", root.isSkipped());
        assertFalse("Child should not be skipped initially", child.isSkipped());
        assertFalse("Grandchild should not be skipped initially", grandchild.isSkipped());

        // Exercise the method under test
        root.deepMarkAsSkipped();

        // All models in the hierarchy must now be marked as skipped
        assertTrue("Root should be marked as skipped", root.isSkipped());
        assertTrue("Child should be marked as skipped", child.isSkipped());
        assertTrue("Grandchild should be marked as skipped", grandchild.isSkipped());
    }
}
