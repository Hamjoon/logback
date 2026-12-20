package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Model#getSubModels()}.
 */
public class Model_getSubModels_15_SBTest {

    @Test
    public void testGetSubModels() throws Exception {
        // Prepare a list with a single mocked child model
        List<Model> expectedList = new ArrayList<>();
        Model child = Mockito.mock(Model.class);
        expectedList.add(child);

        // Create a mock of Model that calls real methods (so getSubModels() executes the actual code)
        Model model = Mockito.mock(Model.class, Mockito.CALLS_REAL_METHODS);

        // Inject the prepared list into the private 'subModels' field of the Model instance
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        subModelsField.set(model, expectedList);

        // Invoke the method under test
        List<Model> actualList = model.getSubModels();

        // Verify that the returned list is the same instance we injected
        assertSame("getSubModels should return the exact list stored in the field", expectedList, actualList);

        // Verify that the list contains the expected child
        assertEquals("List size should be 1", 1, actualList.size());
        assertSame("The child model should be the one we added", child, actualList.get(0));

        // Mutate the returned list and ensure the underlying field reflects the change
        Model anotherChild = Mockito.mock(Model.class);
        actualList.add(anotherChild);
        assertEquals("After mutation, the injected list should have size 2", 2, expectedList.size());
        assertSame("The newly added element should be present in the injected list", anotherChild, expectedList.get(1));
    }
}
