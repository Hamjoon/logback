package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addDependencyDefinition_20_SBTest {

    @Test
    public void testAddDependencyDefinition() throws Exception {
        // Arrange: create a fresh ModelInterpretationContext with a simple Context implementation
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // DependencyDefinition requires a Model and a String name.
        // For the purpose of this test we can safely pass a null Model (the class does not
        // dereference it in the addDependencyDefinition path) and an arbitrary name.
        DependencyDefinition dd = new DependencyDefinition(null, "testDependency");

        // Act: add the dependency definition
        mic.addDependencyDefinition(dd);

        // Assert: the internal list must contain the added definition.
        // The list is private, so we reach it via reflection.
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<DependencyDefinition> list = (List<DependencyDefinition>) listField.get(mic);

        assertNotNull("dependencyDefinitionList should have been initialised", list);
        assertEquals("Exactly one DependencyDefinition should have been added", 1, list.size());
        assertSame("The stored DependencyDefinition should be the same instance that was added",
                dd, list.get(0));
    }
}
