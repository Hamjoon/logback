package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#getSubModels()}.
 */
public class Model_getSubModels_15_SBTest {

    @Test
    public void testGetSubModels() throws Exception {
        // Arrange: create a Model instance (using an anonymous subclass because Model may be abstract)
        Model model = new Model() {
            // no additional behaviour needed
        };

        // Prepare a list of sub‑models (using simple mocks for clarity)
        Model subModel1 = new Model() {};
        Model subModel2 = new Model() {};
        List<Model> expectedList = new ArrayList<>(Arrays.asList(subModel1, subModel2));

        // Use reflection to inject the list into the private 'subModels' field of Model
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        subModelsField.set(model, expectedList);

        // Act: retrieve the sub‑models via the public getter
        List<Model> actualList = model.getSubModels();

        // Assert: the returned list should be the same instance we injected
        assertSame("getSubModels should return the exact list stored in the field", expectedList, actualList);

        // Additionally, verify the contents are as expected
        assertEquals("The size of the returned list should match the injected list", expectedList.size(), actualList.size());
        assertTrue("The returned list should contain subModel1", actualList.contains(subModel1));
        assertTrue("The returned list should contain subModel2", actualList.contains(subModel2));
    }
}
