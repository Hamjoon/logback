package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getDependencyDefinitions_23_STest {

    @Test
    public void testGetDependencyDefinitions() {
        // -----------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext with all collaborators
        // mocked. The constructor of ModelInterpretationContext (as of Logback
        // 1.5.x) expects the following arguments:
        //   Context, Model, PropertyContainer, BeanDescriptionCache,
        //   DefaultNestedComponentRegistry
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);
        BeanDescriptionCache mockBeanCache = Mockito.mock(BeanDescriptionCache.class);
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                mockModel,
                mockPropertyContainer,
                mockBeanCache,
                mockRegistry
        );

        // Initially the list must be empty
        List<DependencyDefinition> initialList = mic.getDependencyDefinitions();
        assertNotNull("Dependency list should never be null", initialList);
        assertTrue("Dependency list should be empty initially", initialList.isEmpty());

        // -----------------------------------------------------------------
        // Act – add a synthetic DependencyDefinition and verify the list
        // -----------------------------------------------------------------
        // The DependencyDefinition constructor expects a Model instance as
        // its first argument (the model that declares the dependency) and the
        // fully‑qualified class name of the dependency.
        DependencyDefinition dep = new DependencyDefinition(mockModel,
                "ch.qos.logback.core.Appender");
        mic.addDependencyDefinition(dep);

        List<DependencyDefinition> afterAdd = mic.getDependencyDefinitions();

        // -----------------------------------------------------------------
        // Assert – the list now contains exactly the element we added
        // -----------------------------------------------------------------
        assertNotNull(afterAdd);
        assertEquals("Dependency list should contain exactly one element after addition",
                1, afterAdd.size());
        assertSame("The stored DependencyDefinition should be the same instance that was added",
                dep, afterAdd.get(0));
    }
}
