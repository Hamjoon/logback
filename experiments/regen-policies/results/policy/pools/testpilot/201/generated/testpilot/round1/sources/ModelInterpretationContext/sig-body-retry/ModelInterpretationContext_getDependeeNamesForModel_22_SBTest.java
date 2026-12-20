package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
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
        // -----------------------------------------------------------------
        // 1️⃣  Build a proper ModelInterpretationContext instance.
        //    The class does not have a no‑arg constructor – it requires a
        //    Logback Context (or a ContextBase implementation).  Using a
        //    real ContextBase keeps the test simple and avoids extra mocks.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // -----------------------------------------------------------------
        // 2️⃣  Mock two distinct Model instances that will act as “dependers”.
        // -----------------------------------------------------------------
        Model modelA = Mockito.mock(Model.class);
        Model modelB = Mockito.mock(Model.class);

        // -----------------------------------------------------------------
        // 3️⃣  Mock three DependencyDefinition objects.
        //    dd1 & dd2 refer to modelA, dd3 refers to modelB.
        // -----------------------------------------------------------------
        DependencyDefinition dd1 = Mockito.mock(DependencyDefinition.class);
        DependencyDefinition dd2 = Mockito.mock(DependencyDefinition.class);
        DependencyDefinition dd3 = Mockito.mock(DependencyDefinition.class);

        Mockito.when(dd1.getDepender()).thenReturn(modelA);
        Mockito.when(dd1.getDependee()).thenReturn("firstDep");

        Mockito.when(dd2.getDepender()).thenReturn(modelA);
        Mockito.when(dd2.getDependee()).thenReturn("secondDep");

        Mockito.when(dd3.getDepender()).thenReturn(modelB);
        Mockito.when(dd3.getDependee()).thenReturn("otherDep");

        // -----------------------------------------------------------------
        // 4️⃣  Assemble the internal dependency list that ModelInterpretationContext
        //    expects to hold.  The field is private, so we inject it via reflection.
        // -----------------------------------------------------------------
        List<DependencyDefinition> internalList = new ArrayList<>();
        internalList.add(dd1);
        internalList.add(dd2);
        internalList.add(dd3);

        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        listField.set(mic, internalList);

        // -----------------------------------------------------------------
        // 5️⃣  Verify the behaviour for modelA (should return two dependencies).
        // -----------------------------------------------------------------
        List<String> depsForA = mic.getDependeeNamesForModel(modelA);
        assertNotNull("Result should not be null", depsForA);
        assertEquals("modelA should have exactly 2 dependencies", 2, depsForA.size());
        assertTrue("firstDep should be present", depsForA.contains("firstDep"));
        assertTrue("secondDep should be present", depsForA.contains("secondDep"));

        // -----------------------------------------------------------------
        // 6️⃣  Verify the behaviour for modelB (should return one dependency).
        // -----------------------------------------------------------------
        List<String> depsForB = mic.getDependeeNamesForModel(modelB);
        assertNotNull("Result should not be null", depsForB);
        assertEquals("modelB should have exactly 1 dependency", 1, depsForB.size());
        assertEquals("otherDep should be the only dependency", "otherDep", depsForB.get(0));

        // -----------------------------------------------------------------
        // 7️⃣  Verify the behaviour for a model with no dependencies.
        // -----------------------------------------------------------------
        Model modelC = Mockito.mock(Model.class);
        List<String> depsForC = mic.getDependeeNamesForModel(modelC);
        assertNotNull("Result should not be null", depsForC);
        assertTrue("modelC should have no dependencies", depsForC.isEmpty());
    }
}
