package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getDependencyDefinitions_21_SBTest {

    @Test
    public void testGetDependencyDefinitions() throws Exception {
        // Arrange: create a fresh context
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Use reflection to obtain the mutable list that backs the unmodifiable view
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ModelInterpretationContext.DependencyDefinition> mutableList =
                (List<ModelInterpretationContext.DependencyDefinition>) listField.get(mic);

        // Create a mock DependencyDefinition and add it to the mutable list
        ModelInterpretationContext.DependencyDefinition mockDef =
                Mockito.mock(ModelInterpretationContext.DependencyDefinition.class);
        mutableList.add(mockDef);

        // Act: retrieve the unmodifiable list via the public API
        List<ModelInterpretationContext.DependencyDefinition> depDefs = mic.getDependencyDefinitions();

        // Assert: the list contains exactly the element we added
        assertEquals("Expected exactly one dependency definition", 1, depDefs.size());
        assertSame("The returned element should be the same mock we added", mockDef, depDefs.get(0));

        // Assert: the returned list is unmodifiable
        try {
            depDefs.add(Mockito.mock(ModelInterpretationContext.DependencyDefinition.class));
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Also verify that the original mutable list still reflects the single element
        assertEquals("Mutable backing list should still contain one element", 1, mutableList.size());
    }
}
