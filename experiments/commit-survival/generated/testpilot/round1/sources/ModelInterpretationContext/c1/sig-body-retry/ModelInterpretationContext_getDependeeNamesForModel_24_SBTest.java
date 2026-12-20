package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

/**
 * Tests {@link ModelInterpretationContext#getDependeeNamesForModel(Model)}.
 *
 * The test builds a {@link ModelInterpretationContext} instance, injects a
 * synthetic {@code dependencyDefinitionList} via reflection (using the
 * package‑private {@code DependencyDefinition} inner class) and verifies that
 * the method returns the correct dependant names for a given {@link Model}.
 */
public class ModelInterpretationContext_getDependeeNamesForModel_24_SBTest {

    @Test
    public void testGetDependeeNamesForModel() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the context and two mock Model objects
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        Model modelA = Mockito.mock(Model.class);
        Model modelB = Mockito.mock(Model.class);
        Model modelC = Mockito.mock(Model.class); // will have no dependencies

        // -----------------------------------------------------------------
        // Build DependencyDefinition instances via reflection
        // -----------------------------------------------------------------
        // The inner class is package‑private, so we obtain it by name.
        Class<?> ddClass = Class.forName(
                "ch.qos.logback.core.model.processor.ModelInterpretationContext$DependencyDefinition");

        // Constructor signature: DependencyDefinition(Model depender, String dependee)
        Constructor<?> ddCtor = ddClass.getDeclaredConstructor(Model.class, String.class);
        ddCtor.setAccessible(true);

        Object dd1 = ddCtor.newInstance(modelA, "firstDep");
        Object dd2 = ddCtor.newInstance(modelA, "secondDep");
        Object dd3 = ddCtor.newInstance(modelB, "onlyDepForB");

        // -----------------------------------------------------------------
        // Inject the list of DependencyDefinition objects into the context
        // -----------------------------------------------------------------
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> depList = (List<Object>) listField.get(mic);
        if (depList == null) {
            depList = new ArrayList<>();
            listField.set(mic, depList);
        }
        depList.add(dd1);
        depList.add(dd2);
        depList.add(dd3);

        // -----------------------------------------------------------------
        // Act – query the context for each model
        // -----------------------------------------------------------------
        List<String> depsForA = mic.getDependeeNamesForModel(modelA);
        List<String> depsForB = mic.getDependeeNamesForModel(modelB);
        List<String> depsForC = mic.getDependeeNamesForModel(modelC);

        // -----------------------------------------------------------------
        // Assert – verify the returned lists match the injected definitions
        // -----------------------------------------------------------------
        assertThat("Model A should have two dependencies in insertion order",
                depsForA, contains("firstDep", "secondDep"));

        assertThat("Model B should have a single dependency",
                depsForB, contains("onlyDepForB"));

        assertTrue("Model C has no dependencies, list must be empty", depsForC.isEmpty());
    }
}
