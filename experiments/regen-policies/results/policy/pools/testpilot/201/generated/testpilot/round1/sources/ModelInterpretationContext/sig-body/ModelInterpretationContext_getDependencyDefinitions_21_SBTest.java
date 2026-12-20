package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ModelInterpretationContext#getDependencyDefinitions()}.
 */
public class ModelInterpretationContext_getDependencyDefinitions_21_SBTest {

    @Test
    public void testGetDependencyDefinitions() throws Exception {
        // Arrange – create a context and inject a mock DependencyDefinition into the
        // internal mutable list via reflection.
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Obtain the private field that holds the mutable list.
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<DependencyDefinition> internalList = (List<DependencyDefinition>) listField.get(mic);

        // Create a mock DependencyDefinition and add it to the internal list.
        DependencyDefinition mockDef = Mockito.mock(DependencyDefinition.class);
        internalList.add(mockDef);

        // Act – retrieve the (unmodifiable) list exposed by the public API.
        List<DependencyDefinition> exposedList = mic.getDependencyDefinitions();

        // Assert – the list contains the mock we added.
        assertThat(exposedList, contains(mockDef));

        // Assert – the returned list is unmodifiable.
        try {
            exposedList.add(Mockito.mock(DependencyDefinition.class));
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
