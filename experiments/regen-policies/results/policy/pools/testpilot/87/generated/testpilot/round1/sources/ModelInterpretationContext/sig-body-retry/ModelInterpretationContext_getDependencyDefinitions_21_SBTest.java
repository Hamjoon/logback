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
        List<Object> mutableList = (List<Object>) listField.get(mic);

        // Create a dummy object (could be a mock) and add it to the mutable list
        Object dummy = new Object();
        mutableList.add(dummy);

        // Act: retrieve the unmodifiable list via the public API
        List<?> depDefs = mic.getDependencyDefinitions();

        // Assert: the list contains exactly the element we added
        assertEquals("Expected exactly one dependency definition", 1, depDefs.size());
        assertSame("The returned element should be the same object we added", dummy, depDefs.get(0));

        // Assert: the returned list is unmodifiable
        try {
            depDefs.add(Mockito.mock(Object.class));
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Also verify that the original mutable list still reflects the single element
        assertEquals("Mutable backing list should still contain one element", 1, mutableList.size());
    }
}
