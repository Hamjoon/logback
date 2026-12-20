package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelInterpretationContext_addDependencyDefinition_22_STest {

    @Test
    public void testAddDependencyDefinition() throws Exception {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Create a mock DependencyDefinition
        DependencyDefinition mockDepDef = Mockito.mock(DependencyDefinition.class);

        // Act: add the dependency definition
        mic.addDependencyDefinition(mockDepDef);

        // Use reflection to access the private collection that stores the definitions
        Field field = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<DependencyDefinition> depList = (List<DependencyDefinition>) field.get(mic);

        // Assert: the list should contain exactly the added definition
        assertThat("Dependency list should not be null", depList, is(notNullValue()));
        assertThat("Dependency list should contain exactly one element", depList, hasSize(1));
        assertThat("The stored dependency definition should be the one we added", depList, contains(mockDepDef));
    }
}
