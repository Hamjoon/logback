package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addDependencyDefinition_22_SBTest {

    @Test
    public void testAddDependencyDefinition() throws Exception {
        // Arrange – create a ModelInterpretationContext with minimal required collaborators
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Create a mock DependencyDefinition to add
        DependencyDefinition mockDepDef = Mockito.mock(DependencyDefinition.class);

        // Act – invoke the method under test
        mic.addDependencyDefinition(mockDepDef);

        // Assert – use reflection to inspect the private list that stores the definitions
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<DependencyDefinition> list = (List<DependencyDefinition>) listField.get(mic);

        assertNotNull("The internal dependency definition list should not be null", list);
        assertEquals("The list should contain exactly one element after addDependencyDefinition", 1, list.size());
        assertSame("The element in the list should be the same instance that was added", mockDepDef, list.get(0));
    }
}
