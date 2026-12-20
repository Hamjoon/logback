package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ModelInterpretationContext#addDependencyDefinition(DependencyDefinition)}.
 */
public class ModelInterpretationContext_addDependencyDefinition_20_STest {

    @Test
    public void testAddDependencyDefinition() throws Exception {
        // Arrange: create a fresh interpretation context with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a mock DependencyDefinition (the concrete class does not expose a getName() method)
        DependencyDefinition dd = Mockito.mock(DependencyDefinition.class);

        // Act: add the dependency definition to the context
        mic.addDependencyDefinition(dd);

        // Assert: the internal map of dependency definitions contains the added instance.
        // The map is a private field; we access it via reflection to keep the test
        // independent of the exact public API of ModelInterpretationContext.
        Field mapField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, DependencyDefinition> depMap = (Map<String, DependencyDefinition>) mapField.get(mic);

        assertNotNull("The internal dependency map should not be null", depMap);
        assertTrue("The dependency map should contain the added definition",
                depMap.containsValue(dd));
    }
}
