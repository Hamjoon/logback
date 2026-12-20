package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addDependencyDefinition_22_STest {

    @Test
    public void testAddDependencyDefinition() throws Exception {
        // Arrange: create a mock Context (required by the constructor)
        Context mockContext = Mockito.mock(Context.class);

        // Create the object under test
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a mock DependencyDefinition and stub its getName() method
        DependencyDefinition mockDepDef = Mockito.mock(DependencyDefinition.class);
        String depName = "myDependency";
        Mockito.when(mockDepDef.getName()).thenReturn(depName);

        // Act: add the dependency definition
        mic.addDependencyDefinition(mockDepDef);

        // Assert: the internal map should contain the entry.
        // The map is private, so we access it via reflection.
        Field mapField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, DependencyDefinition> depMap = (Map<String, DependencyDefinition>) mapField.get(mic);

        assertNotNull("Dependency map should have been initialised", depMap);
        assertTrue("Dependency map should contain the added definition", depMap.containsKey(depName));
        assertSame("Stored definition should be the same instance that was added", mockDepDef, depMap.get(depName));
    }
}
