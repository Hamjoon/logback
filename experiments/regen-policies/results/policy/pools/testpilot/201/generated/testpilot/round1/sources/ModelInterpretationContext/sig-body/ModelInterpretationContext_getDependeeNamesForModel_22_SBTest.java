package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getDependeeNamesForModel_22_SBTest {

    @Test
    public void testGetDependeeNamesForModel() throws Exception {
        // Create the context under test
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // Mock two distinct Model instances
        Model modelA = Mockito.mock(Model.class);
        Model modelB = Mockito.mock(Model.class);

        // Mock DependencyDefinition objects
        DependencyDefinition dd1 = Mockito.mock(DependencyDefinition.class);
        DependencyDefinition dd2 = Mockito.mock(DependencyDefinition.class);
        DependencyDefinition dd3 = Mockito.mock(DependencyDefinition.class);

        // Configure the mocks:
        // dd1 and dd2 depend on modelA, dd3 depends on modelB
        Mockito.when(dd1.getDepender()).thenReturn(modelA);
        Mockito.when(dd1.getDependee()).thenReturn("firstDep");
        Mockito.when(dd2.getDepender()).thenReturn(modelA);
        Mockito.when(dd2.getDependee()).thenReturn("secondDep");
        Mockito.when(dd3.getDepender()).thenReturn(modelB);
        Mockito.when(dd3.getDependee()).thenReturn("otherDep");

        // Assemble the internal dependency list
        List<DependencyDefinition> internalList = new ArrayList<>();
        internalList.add(dd1);
        internalList.add(dd2);
        internalList.add(dd3);

        // Inject the list into the private field of ModelInterpretationContext
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        listField.set(mic, internalList);

        // ---- Verify for modelA ----
        List<String> depsForA = mic.getDependeeNamesForModel(modelA);
        assertNotNull("Result should not be null", depsForA);
        assertEquals("modelA should have exactly 2 dependencies", 2, depsForA.size());
        assertTrue("firstDep should be present", depsForA.contains("firstDep"));
        assertTrue("secondDep should be present", depsForA.contains("secondDep"));

        // ---- Verify for modelB ----
        List<String> depsForB = mic.getDependeeNamesForModel(modelB);
        assertNotNull("Result should not be null", depsForB);
        assertEquals("modelB should have exactly 1 dependency", 1, depsForB.size());
        assertEquals("otherDep should be the only dependency", "otherDep", depsForB.get(0));

        // ---- Verify for a model with no dependencies ----
        Model modelC = Mockito.mock(Model.class);
        List<String> depsForC = mic.getDependeeNamesForModel(modelC);
        assertNotNull("Result should not be null", depsForC);
        assertTrue("modelC should have no dependencies", depsForC.isEmpty());
    }
}
