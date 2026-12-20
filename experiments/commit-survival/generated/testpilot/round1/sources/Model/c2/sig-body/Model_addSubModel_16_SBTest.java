package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link Model#addSubModel(Model)}.
 */
public class Model_addSubModel_16_SBTest {

    @Test
    public void testAddSubModel() throws Exception {
        // Arrange: create a parent model and a child model.
        Model parent = new Model();   // assumes Model has a public no‑arg constructor
        Model child  = new Model();

        // Act: add the child to the parent.
        parent.addSubModel(child);

        // Assert: the internal sub‑model list contains exactly the child we added.
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> subModels = (List<Model>) subModelsField.get(parent);

        assertEquals("Parent should contain exactly one sub‑model after addSubModel", 1, subModels.size());
        assertSame("The stored sub‑model should be the same instance that was added", child, subModels.get(0));
    }
}
