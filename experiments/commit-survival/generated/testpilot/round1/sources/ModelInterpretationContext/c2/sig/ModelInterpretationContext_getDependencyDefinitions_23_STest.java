package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DependencyDefinition;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getDependencyDefinitions_23_STest {

    @Test
    public void testGetDependencyDefinitions() {
        // Create a fresh ModelInterpretationContext instance.
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // Retrieve the dependency definitions list.
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();

        // Verify that the list is not null.
        assertNotNull("The dependency definitions list should never be null.", deps);

        // Verify that the list is initially empty.
        assertTrue("A newly created ModelInterpretationContext should have no dependency definitions.", deps.isEmpty());
    }
}
