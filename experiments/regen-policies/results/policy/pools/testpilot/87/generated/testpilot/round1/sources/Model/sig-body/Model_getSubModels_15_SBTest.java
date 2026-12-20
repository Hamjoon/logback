package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#getSubModels()}.
 *
 * The test creates a {@link Model} instance, injects a known list of sub‑models
 * via reflection (because the field is package‑private / private in the
 * production code) and then verifies that {@code getSubModels()} returns the
 * exact same list instance.
 */
public class Model_getSubModels_15_SBTest {

    @Test
    public void testGetSubModels() throws Exception {
        // Arrange: create a Model instance and a list of dummy sub‑models.
        Model model = new Model();
        List<Model> expectedSubModels = new ArrayList<>();

        // Populate the list with two distinct Model objects (could be mocks or real).
        Model subModel1 = new Model();
        Model subModel2 = new Model();
        expectedSubModels.add(subModel1);
        expectedSubModels.add(subModel2);

        // Use reflection to set the private 'subModels' field inside Model.
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        subModelsField.set(model, expectedSubModels);

        // Act: retrieve the sub‑models via the public getter.
        List<Model> actualSubModels = model.getSubModels();

        // Assert: the returned list is the same instance we injected.
        assertSame("The getter should return the exact list stored in the field", 
                   expectedSubModels, actualSubModels);

        // Additionally, verify the content of the list.
        assertEquals("The list should contain exactly two elements", 2, actualSubModels.size());
        assertTrue("First element should be subModel1", actualSubModels.contains(subModel1));
        assertTrue("Second element should be subModel2", actualSubModels.contains(subModel2));
    }
}
