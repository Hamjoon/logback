package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link Model#deepMarkAsSkipped()}.
 * The test creates a small hierarchy of concrete {@link Model} instances,
 * invokes {@code deepMarkAsSkipped()} on the root and verifies that the
 * {@code skipped} flag is set on the root as well as on every descendant.
 */
public class Model_deepMarkAsSkipped_5_SBTest {

    /**
     * Simple concrete implementation of the abstract {@link Model} class
     * that stores its sub‑models in an {@link ArrayList}.
     */
    private static class TestModel extends Model {
        private final List<Model> subModels = new ArrayList<>();

        @Override
        public List<Model> getSubModels() {
            return subModels;
        }

        @Override
        public void addSubModel(Model subModel) {
            subModels.add(subModel);
        }
    }

    @Test
    public void testDeepMarkAsSkipped() {
        // Build a model tree:
        // root
        // ├─ child1
        // │   └─ grandChild
        // └─ child2
        TestModel root = new TestModel();
        TestModel child1 = new TestModel();
        TestModel child2 = new TestModel();
        TestModel grandChild = new TestModel();

        root.addSubModel(child1);
        root.addSubModel(child2);
        child1.addSubModel(grandChild);

        // Pre‑condition: nothing is marked as skipped
        assertFalse(root.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());
        assertFalse(grandChild.isSkipped());

        // Exercise the method under test
        root.deepMarkAsSkipped();

        // Verify that the flag is set on the whole hierarchy
        assertTrue("Root should be marked as skipped", root.isSkipped());
        assertTrue("Child1 should be marked as skipped", child1.isSkipped());
        assertTrue("Child2 should be marked as skipped", child2.isSkipped());
        assertTrue("GrandChild should be marked as skipped", grandChild.isSkipped());
    }
}
