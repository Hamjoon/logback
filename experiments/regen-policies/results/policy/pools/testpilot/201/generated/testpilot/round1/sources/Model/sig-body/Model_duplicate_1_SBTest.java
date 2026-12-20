package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Model#duplicate(Model)}.
 */
public class Model_duplicate_1_SBTest {

    /**
     * Simple concrete implementation of {@link Model} that records calls to
     * {@code makeNewInstance()} and {@code mirror(Model)} and stores its
     * sub‑models in a mutable list.
     */
    static class SimpleModel extends Model {
        // flags to verify that the methods were invoked
        boolean makeNewInstanceCalled = false;
        Model mirroredFrom = null;

        // expose the sub‑model list (the original Model class uses a protected
        // field called subModels – we mimic that here)
        final List<Model> subModels = new ArrayList<>();

        @Override
        public Model makeNewInstance() {
            makeNewInstanceCalled = true;
            return new SimpleModel();
        }

        @Override
        public void mirror(Model that) {
            mirroredFrom = that;
        }

        // The original Model class provides direct access to the sub‑model list.
        // For the purpose of the test we expose it via a getter.
        @Override
        public List<Model> getSubModels() {
            return subModels;
        }
    }

    @Test
    public void testDuplicate() {
        // Build a model hierarchy: root -> child
        SimpleModel root = new SimpleModel();
        SimpleModel child = new SimpleModel();
        root.subModels.add(child);

        // Perform the duplication
        Model copy = Model.duplicate(root);

        // -----------------------------------------------------------------
        // 1. The returned object must be a new instance (not the same reference)
        // -----------------------------------------------------------------
        assertNotSame("duplicate should return a new instance", root, copy);
        assertTrue("copy should be a SimpleModel", copy instanceof SimpleModel);
        SimpleModel copyRoot = (SimpleModel) copy;

        // -----------------------------------------------------------------
        // 2. makeNewInstance() must have been called on the original root
        // -----------------------------------------------------------------
        assertTrue("makeNewInstance() should have been called on the original root",
                root.makeNewInstanceCalled);

        // -----------------------------------------------------------------
        // 3. mirror() must have been called on the copy with the original as argument
        // -----------------------------------------------------------------
        assertSame("mirror should have been called with the original root",
                root, copyRoot.mirroredFrom);

        // -----------------------------------------------------------------
        // 4. The sub‑model list must contain a duplicated child (deep copy)
        // -----------------------------------------------------------------
        assertEquals("copy should have exactly one sub‑model", 1, copyRoot.subModels.size());
        Model copyChild = copyRoot.subModels.get(0);
        assertNotSame("child should be duplicated (different reference)", child, copyChild);
        assertTrue("duplicated child should also be a SimpleModel", copyChild instanceof SimpleModel);
        SimpleModel copyChildSimple = (SimpleModel) copyChild;

        // -----------------------------------------------------------------
        // 5. The duplicated child must have its own makeNewInstance() and mirror() invoked
        // -----------------------------------------------------------------
        assertTrue("makeNewInstance() should have been called on the original child",
                child.makeNewInstanceCalled);
        assertSame("mirror on duplicated child should receive the original child",
                child, copyChildSimple.mirroredFrom);

        // -----------------------------------------------------------------
        // 6. The duplicated child must have an empty sub‑model list (no further recursion)
        // -----------------------------------------------------------------
        assertTrue("duplicated child should have no sub‑models", copyChildSimple.subModels.isEmpty());
    }
}
