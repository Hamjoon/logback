package ch.qos.logback.core.model;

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
        // Create a concrete instance of Model (the class is likely abstract, so we use an anonymous subclass)
        Model parent = new Model() {};
        Model child  = new Model() {};

        // Exercise the method under test
        parent.addSubModel(child);

        // Use reflection to obtain the private 'subModels' field
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> subModels = (List<Model>) subModelsField.get(parent);

        // Verify that the child model was added
        assertNotNull("subModels list should not be null", subModels);
        assertEquals("subModels list should contain exactly one element", 1, subModels.size());
        assertSame("The element in subModels should be the child model that was added", child, subModels.get(0));
    }
}
