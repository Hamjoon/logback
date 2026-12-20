package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Model#duplicate(Model)}.
 */
public class Model_duplicate_1_SBTest {

    /**
     * Simple concrete implementation of {@link Model} used for testing.
     */
    static class TestModel extends Model {
        private final String id;

        TestModel(String id) {
            this.id = id;
            // initialise the sub‑model list (the base class may already do this,
            // but we keep it explicit for clarity)
            this.subModels = new ArrayList<>();
        }

        /** Returns the identifier of this model (used only for assertions). */
        String getId() {
            return id;
        }

        /** Creates a fresh instance of the same concrete type. */
        @Override
        public Model makeNewInstance() {
            return new TestModel(this.id);
        }

        /** Copies the logical state from the source model. */
        @Override
        public void mirror(Model that) {
            // In this simple test the only state is the identifier, which is already
            // set by the constructor of the new instance.  The method is present
            // solely to verify that it is invoked during duplication.
        }
    }

    @Test
    public void testDuplicate() {
        // Build a model hierarchy: root -> child1 -> child2
        TestModel child2 = new TestModel("child2");
        TestModel child1 = new TestModel("child1");
        child1.subModels.add(child2);
        TestModel root = new TestModel("root");
        root.subModels.add(child1);

        // Perform the duplication
        Model copyRoot = Model.duplicate(root);

        // --------------------------------------------------------------------
        // Verify top‑level copy
        // --------------------------------------------------------------------
        assertNotSame("duplicate should return a new instance", root, copyRoot);
        assertTrue("duplicate should return a TestModel", copyRoot instanceof TestModel);
        TestModel copyRootCast = (TestModel) copyRoot;
        assertEquals("identifier should be copied", root.getId(), copyRootCast.getId());

        // --------------------------------------------------------------------
        // Verify first‑level child
        // --------------------------------------------------------------------
        assertEquals("root should have exactly one sub‑model", 1, copyRootCast.subModels.size());
        Model copyChild1 = copyRootCast.subModels.get(0);
        assertNotSame("first‑level child should be a new instance", child1, copyChild1);
        assertTrue(copyChild1 instanceof TestModel);
        TestModel copyChild1Cast = (TestModel) copyChild1;
        assertEquals("first‑level identifier should be copied", child1.getId(), copyChild1Cast.getId());

        // --------------------------------------------------------------------
        // Verify second‑level child (nested)
        // --------------------------------------------------------------------
        assertEquals("first‑level child should have exactly one sub‑model", 1, copyChild1Cast.subModels.size());
        Model copyChild2 = copyChild1Cast.subModels.get(0);
        assertNotSame("second‑level child should be a new instance", child2, copyChild2);
        assertTrue(copyChild2 instanceof TestModel);
        TestModel copyChild2Cast = (TestModel) copyChild2;
        assertEquals("second‑level identifier should be copied", child2.getId(), copyChild2Cast.getId());

        // --------------------------------------------------------------------
        // Mutate original hierarchy and ensure copy is unaffected (deep copy)
        // --------------------------------------------------------------------
        child1.subModels.clear(); // remove child2 from original
        assertEquals("original hierarchy changed", 0, child1.subModels.size());
        assertEquals("duplicate hierarchy must stay unchanged", 1, copyChild1Cast.subModels.size());
    }
}
