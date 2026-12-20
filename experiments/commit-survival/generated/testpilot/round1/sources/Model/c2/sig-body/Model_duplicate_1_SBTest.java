package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the static {@code Model.duplicate(Model)} method.
 */
public class Model_duplicate_1_SBTest {

    @Test
    public void testDuplicate() {
        // create a sub‑model and attach it to the original model
        TestModel sub = new TestModel("sub");
        TestModel original = new TestModel("original");
        original.subModels.add(sub);   // Model defines a protected List<Model> subModels

        // invoke the method under test
        Model copy = Model.duplicate(original);

        // the returned object must be a new instance, not the original
        assertNotSame("duplicate should return a new instance", original, copy);
        assertTrue("duplicate should return a TestModel", copy instanceof TestModel);
        TestModel copyModel = (TestModel) copy;

        // mirror() must have been called on the copy
        assertTrue("mirror should have been invoked on the copy", copyModel.mirrorCalled);

        // the copy must contain a duplicated sub‑model
        assertEquals("copy should contain exactly one sub‑model", 1, copyModel.subModels.size());
        Model copySub = copyModel.subModels.get(0);
        assertNotSame("sub‑model must be duplicated, not the same instance", sub, copySub);
        assertTrue("duplicated sub‑model should be a TestModel", copySub instanceof TestModel);
        TestModel copySubModel = (TestModel) copySub;

        // mirror() must also have been called on the duplicated sub‑model
        assertTrue("mirror should have been invoked on the duplicated sub‑model", copySubModel.mirrorCalled);
    }

    /**
     * Minimal concrete implementation of {@link Model} that records calls to {@code mirror}
     * and provides a simple {@code makeNewInstance} implementation.
     */
    static class TestModel extends Model {
        final String id;
        boolean mirrorCalled = false;

        TestModel(String id) {
            this.id = id;
        }

        @Override
        public Model makeNewInstance() {
            // create a fresh instance with a distinct identifier
            return new TestModel(this.id + "_copy");
        }

        @Override
        public void mirror(Model that) {
            // simply record that the method was invoked
            this.mirrorCalled = true;
        }

        // The protected field {@code subModels} is inherited from Model,
        // so we can use it directly in the test.
    }
}
