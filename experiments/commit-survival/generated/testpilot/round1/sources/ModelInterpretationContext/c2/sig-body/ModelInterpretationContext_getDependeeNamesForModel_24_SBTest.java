package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getDependeeNamesForModel_24_SBTest {

    @Test
    public void testGetDependeeNamesForModel() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext and inject a couple of
        // DependencyDefinition objects via reflection.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // two mock Model objects that will act as "depender"
        Model modelA = Mockito.mock(Model.class);
        Model modelB = Mockito.mock(Model.class);

        // the names of the "dependee" objects (these are just strings)
        String dependeeX = "dependeeX";
        String dependeeY = "dependeeY";

        // locate the inner class DependencyDefinition
        Class<?> ddClass = Class.forName(
                "ch.qos.logback.core.model.processor.ModelInterpretationContext$DependencyDefinition");

        // DependencyDefinition likely has a constructor (Model, String)
        Constructor<?> ddCtor = ddClass.getDeclaredConstructor(Model.class, String.class);
        ddCtor.setAccessible(true);

        // create two DependencyDefinition instances:
        //   - modelA depends on dependeeX
        //   - modelA also depends on dependeeY
        //   - modelB has no dependencies (we don't create a definition for it)
        Object dd1 = ddCtor.newInstance(modelA, dependeeX);
        Object dd2 = ddCtor.newInstance(modelA, dependeeY);

        // inject the list into the private field `dependencyDefinitionList`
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

        // -----------------------------------------------------------------
        // Act – ask the context for the dependee names of modelA and modelB
        // -----------------------------------------------------------------
        List<String> resultForA = mic.getDependeeNamesForModel(modelA);
        List<String> resultForB = mic.getDependeeNamesForModel(modelB);

        // -----------------------------------------------------------------
        // Assert – verify that the returned list matches the injected data
        // -----------------------------------------------------------------
        assertNotNull("Result for modelA must not be null", resultForA);
        assertEquals("ModelA should have exactly two dependee names", 2, resultForA.size());
        assertTrue("Result should contain dependeeX", resultForA.contains(dependeeX));
        assertTrue("Result should contain dependeeY", resultForA.contains(dependeeY));

        assertNotNull("Result for modelB must not be null", resultForB);
        assertTrue("ModelB has no dependencies, list should be empty", resultForB.isEmpty());
    }
}
