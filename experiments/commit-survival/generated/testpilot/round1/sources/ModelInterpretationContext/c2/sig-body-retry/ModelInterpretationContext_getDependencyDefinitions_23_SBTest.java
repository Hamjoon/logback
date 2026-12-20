package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelInterpretationContext_getDependencyDefinitions_23_SBTest {

    @Test
    public void testGetDependencyDefinitions() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a ModelInterpretationContext instance.
        //    The real constructor needs a few collaborators; we provide
        //    simple mocks for them.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // The available constructors are:
        //   ModelInterpretationContext(Context)
        //   ModelInterpretationContext(Context, Object)
        //   ModelInterpretationContext(ModelInterpretationContext)
        // The second one can be used to pass the mock Model as an Object.
        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                mockModel   // treated as Object – matches the (Context, Object) ctor
        );

        // -----------------------------------------------------------------
        // 2. Create a mock DependencyDefinition (inner class) and inject it
        //    into the private list `dependencyDefinitionList` via reflection.
        // -----------------------------------------------------------------
        Class<?> depDefClass = Class.forName(
                "ch.qos.logback.core.model.processor.ModelInterpretationContext$DependencyDefinition"
        );
        Object mockDepDef = Mockito.mock(depDefClass);

        // Access the private field that holds the mutable list.
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> mutableList = (List<Object>) listField.get(mic);
        mutableList.add(mockDepDef);

        // -----------------------------------------------------------------
        // 3. Retrieve the (unmodifiable) list via the public API.
        // -----------------------------------------------------------------
        List<?> returned = mic.getDependencyDefinitions();

        // -----------------------------------------------------------------
        // 4. Verify the content is exactly the mock we inserted.
        // -----------------------------------------------------------------
        assertThat(returned, hasSize(1));
        assertSame("The returned list must contain the same instance that was added",
                mockDepDef, returned.get(0));

        // -----------------------------------------------------------------
        // 5. Verify the list is unmodifiable – any attempt to change it must
        //    throw UnsupportedOperationException.
        // -----------------------------------------------------------------
        try {
            // need a raw cast because returned is List<?>
            ((List) returned).add(Mockito.mock(depDefClass));
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Also verify that the original mutable list is still modifiable (sanity check)
        Object anotherMock = Mockito.mock(depDefClass);
        mutableList.add(anotherMock);
        assertThat(returned, hasSize(2));
        assertSame(anotherMock, returned.get(1));
    }
}
