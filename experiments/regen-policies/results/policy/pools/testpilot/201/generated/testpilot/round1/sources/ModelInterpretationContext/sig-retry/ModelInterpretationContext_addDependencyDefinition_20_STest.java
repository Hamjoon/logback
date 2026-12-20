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
        // Arrange: create a fresh ModelInterpretationContext with a dummy Context
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Create a mock DependencyDefinition that returns a predictable key/name
        DependencyDefinition dd = Mockito.mock(DependencyDefinition.class);
        // In the current Logback source the key used by ModelInterpretationContext is obtained via getKey()
        Mockito.when(dd.getKey()).thenReturn("myDependency");

        // Act: add the dependency definition
        mic.addDependencyDefinition(dd);

        // Assert: the internal map (named 'dependencyDefinitionMap') now contains the entry
        Field mapField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, DependencyDefinition> map = (Map<String, DependencyDefinition>) mapField.get(mic);

        assertNotNull("The dependency definition map should have been created", map);
        assertTrue("The map should contain the added dependency name", map.containsKey("myDependency"));
        assertSame("The stored DependencyDefinition should be the same instance that was added",
                dd, map.get("myDependency"));
    }
}
