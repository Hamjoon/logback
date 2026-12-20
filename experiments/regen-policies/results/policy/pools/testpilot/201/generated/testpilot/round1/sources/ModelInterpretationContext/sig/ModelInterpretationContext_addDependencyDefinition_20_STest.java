package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addDependencyDefinition_20_STest {

    @Test
    public void testAddDependencyDefinition() throws Exception {
        // Arrange: create a fresh ModelInterpretationContext (it does not need a real Context for this test)
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // Create a mock DependencyDefinition that returns a predictable name
        DependencyDefinition dd = Mockito.mock(DependencyDefinition.class);
        Mockito.when(dd.getName()).thenReturn("myDependency");

        // Act: add the dependency definition
        mic.addDependencyDefinition(dd);

        // Assert: the internal map (named 'dependencyDefinitionMap' in the current Logback source) now contains the entry
        Field mapField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, DependencyDefinition> map = (Map<String, DependencyDefinition>) mapField.get(mic);

        assertNotNull("The dependency definition map should have been created", map);
        assertTrue("The map should contain the added dependency name", map.containsKey("myDependency"));
        assertSame("The stored DependencyDefinition should be the same instance that was added", dd, map.get("myDependency"));
    }
}
