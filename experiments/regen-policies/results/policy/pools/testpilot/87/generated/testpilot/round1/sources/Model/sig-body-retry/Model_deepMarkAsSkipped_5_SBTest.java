package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the recursive behaviour of {@link Model#deepMarkAsSkipped()}.
 * The test builds a small model tree, invokes the method on the root
 * and asserts that every node in the tree is marked as skipped.
 */
public class Model_deepMarkAsSkipped_5_SBTest {

    /**
     * Minimal concrete implementation of {@link Model} required for the test.
     * It stores a list of sub‑models and a boolean flag that is set by
     * {@link #markAsSkipped()}.
     */
    private static class TestModel extends Model {
        private final List<Model> subModels = new ArrayList<>();
        private boolean skipped = false;

        @Override
        public void markAsSkipped() {
            this.skipped = true;
        }

        @Override
        public boolean isSkipped() {
            return this.skipped;
        }

        @Override
        public List<Model> getSubModels() {
            return this.subModels;
        }

        /** Helper to build the tree. */
        @Override
        public void addSubModel(Model m) {
            this.subModels.add(m);
        }
    }

    @Test
    public void testDeepMarkAsSkipped() {
        // Build a model tree:
        //        root
        //       /    \
        //   child1  child2
        //      |
        //  grandChild
        TestModel root = new TestModel();
        TestModel child1 = new TestModel();
        TestModel child2 = new TestModel();
        TestModel grandChild = new TestModel();

        root.addSubModel(child1);
        root.addSubModel(child2);
        child1.addSubModel(grandChild);

        // Verify pre‑condition: nothing is marked as skipped yet.
        assertFalse(root.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());
        assertFalse(grandChild.isSkipped());

        // Exercise the method under test.
        root.deepMarkAsSkipped();

        // All nodes in the hierarchy must now be marked as skipped.
        assertTrue(root.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
        assertTrue(grandChild.isSkipped());
    }
}
