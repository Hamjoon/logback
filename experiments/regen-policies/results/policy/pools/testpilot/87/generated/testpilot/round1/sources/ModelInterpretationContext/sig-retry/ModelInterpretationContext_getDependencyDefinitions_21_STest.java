package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getDependencyDefinitions_21_STest {

    @Test
    public void testGetDependencyDefinitions() {
        // Arrange – create a minimal Model and Context required by the constructor
        Model model = new Model();               // Model has a public no‑arg constructor
        Context context = new ContextBase();     // Simple concrete Context implementation

        // Act – instantiate the class under test (note the correct argument order)
        ModelInterpretationContext mic = new ModelInterpretationContext(context, model);

        // Verify that the list is non‑null and initially empty
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertNotNull("Dependency definitions list should never be null", deps);
        assertTrue("Dependency definitions list should be empty initially", deps.isEmpty());

        // Add a mock DependencyDefinition and verify the list reflects the change
        DependencyDefinition mockDep = Mockito.mock(DependencyDefinition.class);
        deps.add(mockDep);

        assertEquals("Dependency definitions list should contain exactly one element after addition",
                1, deps.size());
        assertSame("The element stored in the list should be the mock we added",
                mockDep, deps.get(0));
    }
}
