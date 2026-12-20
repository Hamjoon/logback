package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getDependeeNamesForModel(Model)}.
 */
public class ModelInterpretationContext_getDependeeNamesForModel_22_STest {

    @Test
    public void testGetDependeeNamesForModel() throws Exception {
        // Arrange: create a fresh context with a mocked Logback Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a mock Model instance
        Model mockModel = Mockito.mock(Model.class);

        // --------------------------------------------------------------------
        // The original API does not expose a public method to register dependee
        // names.  The internal map that stores this information is a private
        // field named "modelDependeeNames".  We use reflection to populate it
        // with the expected data so that getDependeeNamesForModel can be
        // exercised.
        // --------------------------------------------------------------------
        // Obtain the private field
        Field mapField = ModelInterpretationContext.class.getDeclaredField("modelDependeeNames");
        mapField.setAccessible(true);

        // Retrieve (or create) the map instance
        @SuppressWarnings("unchecked")
        Map<Model, List<String>> modelDependeeNames =
                (Map<Model, List<String>>) mapField.get(mic);
        if (modelDependeeNames == null) {
            modelDependeeNames = new HashMap<>();
            mapField.set(mic, modelDependeeNames);
        }

        // Populate the map with the test data
        List<String> dependeeList = new ArrayList<>();
        dependeeList.add("firstDep");
        dependeeList.add("secondDep");
        modelDependeeNames.put(mockModel, dependeeList);
        // --------------------------------------------------------------------

        // Act: retrieve the list of dependee names for the mock model
        List<String> dependeeNames = mic.getDependeeNamesForModel(mockModel);

        // Assert: the list contains exactly the names we added, in insertion order
        assertNotNull("Dependee list should not be null", dependeeNames);
        assertEquals("Exactly two dependee names expected", 2, dependeeNames.size());
        assertEquals("firstDep", dependeeNames.get(0));
        assertEquals("secondDep", dependeeNames.get(1));
    }
}
