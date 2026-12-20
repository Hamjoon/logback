package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Collection;

/**
 * Test class for {@link Model#addSubModel(Model)}.
 * Verifies that the supplied model is stored in the internal {@code subModels}
 * collection after the method call.
 */
public class Model_addSubModel_16_SBTest {

    @Test
    public void testAddSubModel() throws Exception {
        // Arrange: create a parent model and a child model
        Model parent = new Model();
        Model child = new Model();

        // Act: add the child to the parent
        parent.addSubModel(child);

        // Assert: the internal subModels collection now contains the child
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        Object subModelsObj = subModelsField.get(parent);

        assertNotNull("subModels field should not be null", subModelsObj);
        assertTrue("subModels field should be a Collection", subModelsObj instanceof Collection);

        @SuppressWarnings("unchecked")
        Collection<Model> subModels = (Collection<Model>) subModelsObj;

        assertEquals("Exactly one sub‑model should have been added", 1, subModels.size());
        assertTrue("The added sub‑model should be present in the collection", subModels.contains(child));
    }
}
