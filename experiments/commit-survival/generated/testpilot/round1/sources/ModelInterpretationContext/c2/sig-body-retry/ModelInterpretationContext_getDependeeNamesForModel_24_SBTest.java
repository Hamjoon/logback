package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getDependeeNamesForModel_24_SBTest {

    @Test
    public void testGetDependeeNamesForModel() {
        // -----------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext and register a couple of
        // dependencies via the public API.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // two mock Model objects that will act as "depender"
        Model modelA = Mockito.mock(Model.class);
        Model modelB = Mockito.mock(Model.class);

        // the names of the "dependee" objects (these are just strings)
        String dependeeX = "dependeeX";
        String dependeeY = "dependeeY";

        // Register dependencies for modelA using the public method.
        // ModelInterpretationContext provides addDependency(Model, String) for this purpose.
        mic.addDependency(modelA, dependeeX);
        mic.addDependency(modelA, dependeeY);
        // modelB is left without any dependencies.

        // -----------------------------------------------------------------
        // Act – ask the context for the dependee names of modelA and modelB
        // -----------------------------------------------------------------
        List<String> resultForA = mic.getDependeeNamesForModel(modelA);
        List<String> resultForB = mic.getDependeeNamesForModel(modelB);

        // -----------------------------------------------------------------
        // Assert – verify that the returned list matches the injected data
        // -----------------------------------------------------------------
        assertNotNull("Result for modelA must not be null", resultForA);
        assertEquals("ModelA should have exactly two dependee names", 2, resultForA.size());
        assertTrue("Result should contain dependeeX", resultForA.contains(dependeeX));
        assertTrue("Result should contain dependeeY", resultForA.contains(dependeeY));

        assertNotNull("Result for modelB must not be null", resultForB);
        assertTrue("ModelB has no dependencies, list should be empty", resultForB.isEmpty());
    }
}
