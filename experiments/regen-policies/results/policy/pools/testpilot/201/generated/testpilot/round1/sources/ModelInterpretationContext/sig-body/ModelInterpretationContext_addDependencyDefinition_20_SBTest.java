package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addDependencyDefinition_20_SBTest {

    @Test
    public void testAddDependencyDefinition() {
        // Arrange: create a ModelInterpretationContext with mocked collaborators
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Create a mock DependencyDefinition to add
        DependencyDefinition dd = Mockito.mock(DependencyDefinition.class);

        // Act: add the dependency definition
        mic.addDependencyDefinition(dd);

        // Assert: the internal list should contain the added definition
        try {
            Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
            listField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<DependencyDefinition> list = (List<DependencyDefinition>) listField.get(mic);

            assertNotNull("Dependency definition list should not be null", list);
            assertEquals("List size should be 1 after adding a definition", 1, list.size());
            assertSame("The added definition should be the same instance", dd, list.get(0));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access dependencyDefinitionList via reflection: " + e);
        }
    }
}
