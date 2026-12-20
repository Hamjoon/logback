package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#addDependencyDefinition(DependencyDefinition)}.
 */
public class ModelInterpretationContext_addDependencyDefinition_20_STest {

    @Test
    public void testAddDependencyDefinition() {
        // Arrange: create a fresh interpretation context and a mock dependency definition
        ModelInterpretationContext mic = new ModelInterpretationContext();
        DependencyDefinition dd = Mockito.mock(DependencyDefinition.class);
        Mockito.when(dd.getName()).thenReturn("myDependency");

        // Act: add the dependency definition to the context
        mic.addDependencyDefinition(dd);

        // Assert: the definition can be retrieved by its name and is the same instance we added
        DependencyDefinition retrieved = mic.getDependencyDefinition("myDependency");
        assertSame("The retrieved DependencyDefinition should be the same instance that was added",
                dd, retrieved);
    }
}
