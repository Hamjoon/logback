package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addDependencyDefinition_22_SBTest {

    @Test
    public void testAddDependencyDefinition() throws Exception {
        // Arrange: create a fresh context with a mocked Logback Context and a mock DependencyDefinition
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        DependencyDefinition mockDef = Mockito.mock(DependencyDefinition.class);

        // Act: add the mock definition
        mic.addDependencyDefinition(mockDef);

        // Assert: the internal list should contain exactly the added definition
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<DependencyDefinition> list = (List<DependencyDefinition>) listField.get(mic);

        assertNotNull("Dependency definition list should not be null", list);
        assertEquals("List size should be 1 after adding a definition", 1, list.size());
        assertSame("The stored definition should be the same instance that was added", mockDef, list.get(0));
    }
}
