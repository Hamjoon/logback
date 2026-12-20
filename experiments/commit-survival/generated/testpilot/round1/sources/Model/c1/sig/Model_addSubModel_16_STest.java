package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class Model_addSubModel_16_STest {

    @Test
    public void testAddSubModel() throws Exception {
        // create a parent and a child model instance
        Model parent = new Model();
        Model child = new Model();

        // invoke the method under test
        parent.addSubModel(child);

        // -----------------------------------------------------------------
        // Verify that the child has been added to the parent's internal list
        // -----------------------------------------------------------------
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> subModels = (List<Model>) subModelsField.get(parent);
        assertNotNull("Parent's sub‑model list should not be null", subModels);
        assertEquals("Parent should contain exactly one sub‑model after addSubModel", 1, subModels.size());
        assertSame("The stored sub‑model must be the same instance that was added", child, subModels.get(0));

        // ---------------------------------------------------------------
        // Verify that the child's parent reference (if any) points to parent
        // ---------------------------------------------------------------
        // Some implementations keep a back‑reference to the parent; we check it
        // via reflection but tolerate its absence (i.e., the field may not exist).
        try {
            Field parentField = Model.class.getDeclaredField("parent");
            parentField.setAccessible(true);
            Object parentRef = parentField.get(child);
            assertSame("Child's parent reference should point to the parent model", parent, parentRef);
        } catch (NoSuchFieldException ignored) {
            // If the implementation does not keep a back‑reference, the test still
            // passes because the primary contract (adding to the list) is verified.
        }
    }
}
