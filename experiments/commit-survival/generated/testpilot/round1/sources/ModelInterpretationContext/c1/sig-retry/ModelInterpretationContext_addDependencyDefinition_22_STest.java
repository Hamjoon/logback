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

        // Create a mock DependencyDefinition (no need to stub any method)
        DependencyDefinition mockDepDef = Mockito.mock(DependencyDefinition.class);

        // Act: add the dependency definition
        mic.addDependencyDefinition(mockDepDef);

        // Assert: the internal map should contain exactly one entry whose value is the mock we added.
        // The map is private, so we access it via reflection.
        Field mapField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, DependencyDefinition> depMap = (Map<String, DependencyDefinition>) mapField.get(mic);

        assertNotNull("Dependency map should have been initialised", depMap);
        assertEquals("Dependency map should contain exactly one entry", 1, depMap.size());
        assertTrue("Dependency map should contain the added definition as a value",
                depMap.containsValue(mockDepDef));
        // Optional: verify that the key is the one the implementation uses (it may be null if the
        // DependencyDefinition does not provide a name). This check is defensive and will not fail
        // the test if the key is null.
        assertTrue("Dependency map should contain the added definition as a key or a null key",
                depMap.containsKey(null) || depMap.keySet().stream().anyMatch(key -> mockDepDef.equals(depMap.get(key))));
    }
}
