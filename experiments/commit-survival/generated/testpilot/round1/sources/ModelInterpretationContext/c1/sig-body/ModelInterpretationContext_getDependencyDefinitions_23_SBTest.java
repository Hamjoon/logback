package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getDependencyDefinitions_23_SBTest {

    @Test
    public void testGetDependencyDefinitions() {
        // Arrange – create a ModelInterpretationContext with mocked collaborators
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        BeanDescriptionCache beanCache = new BeanDescriptionCache();
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                mockModel,
                beanCache,
                registry
        );

        // Act – add a dependency definition
        String depName = "myAppender";
        String depClass = "ch.qos.logback.core.Appender";
        mic.addDependencyDefinition(depName, depClass);

        // Retrieve the (unmodifiable) list
        List<ModelInterpretationContext.DependencyDefinition> deps = mic.getDependencyDefinitions();

        // Assert – list contains exactly one element with the expected values
        assertEquals("There should be exactly one dependency definition", 1, deps.size());

        ModelInterpretationContext.DependencyDefinition def = deps.get(0);
        assertEquals("Dependency name should match", depName, def.getName());
        assertEquals("Dependency class name should match", depClass, def.getClassName());

        // Assert – the returned list is unmodifiable
        try {
            deps.add(def);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // success – list is unmodifiable
        }
    }
}
