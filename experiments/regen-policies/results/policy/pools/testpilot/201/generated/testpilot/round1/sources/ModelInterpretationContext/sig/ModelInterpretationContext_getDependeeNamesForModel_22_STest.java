package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getDependeeNamesForModel(Model)}.
 */
public class ModelInterpretationContext_getDependeeNamesForModel_22_STest {

    @Test
    public void testGetDependeeNamesForModel() {
        // Arrange: create a fresh context and a mock model
        ModelInterpretationContext mic = new ModelInterpretationContext();
        Model mockModel = Mockito.mock(Model.class);

        // Act: register a few dependee names for the mock model
        mic.addDependeeNameForModel(mockModel, "firstDep");
        mic.addDependeeNameForModel(mockModel, "secondDep");

        // Retrieve the list of dependee names
        List<String> dependeeNames = mic.getDependeeNamesForModel(mockModel);

        // Assert: the list contains exactly the names we added, in insertion order
        assertNotNull("Dependee list should not be null", dependeeNames);
        assertEquals("Exactly two dependee names expected", 2, dependeeNames.size());
        assertEquals("firstDep", dependeeNames.get(0));
        assertEquals("secondDep", dependeeNames.get(1));
    }
}
