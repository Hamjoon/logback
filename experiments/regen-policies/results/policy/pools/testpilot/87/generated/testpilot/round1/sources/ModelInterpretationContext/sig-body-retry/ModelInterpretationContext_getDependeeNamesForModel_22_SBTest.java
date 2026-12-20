package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelInterpretationContext_getDependeeNamesForModel_22_SBTest {

    @Test
    public void testGetDependeeNamesForModel() throws Exception {
        // Mock a Context required by the ModelInterpretationContext constructor
        Context mockContext = Mockito.mock(Context.class);

        // Create the context under test using the appropriate constructor
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Prepare a mutable list to inject as the internal dependency list
        List<DependencyDefinition> depList = new ArrayList<>();

        // Use reflection to replace the private field 'dependencyDefinitionList'
        Field field = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        field.setAccessible(true);
        field.set(mic, depList);

        // Mock two distinct Model instances
        Model modelA = Mockito.mock(Model.class);
        Model modelB = Mockito.mock(Model.class);

        // Mock two DependencyDefinition instances
        DependencyDefinition dd1 = Mockito.mock(DependencyDefinition.class);
        DependencyDefinition dd2 = Mockito.mock(DependencyDefinition.class);

        // Stub the behaviour of the mocks
        Mockito.when(dd1.getDepender()).thenReturn(modelA);
        Mockito.when(dd1.getDependee()).thenReturn("dependee-A1");

        Mockito.when(dd2.getDepender()).thenReturn(modelB);
        Mockito.when(dd2.getDependee()).thenReturn("dependee-B1");

        // Populate the internal list
        depList.add(dd1);
        depList.add(dd2);

        // Verify that the method returns the correct dependee name for modelA
        List<String> resultA = mic.getDependeeNamesForModel(modelA);
        assertThat(resultA, contains("dependee-A1"));
        assertThat(resultA, not(contains("dependee-B1")));

        // Verify that the method returns the correct dependee name for modelB
        List<String> resultB = mic.getDependeeNamesForModel(modelB);
        assertThat(resultB, contains("dependee-B1"));
        assertThat(resultB, not(contains("dependee-A1")));

        // Verify that a model with no dependencies yields an empty list
        Model modelC = Mockito.mock(Model.class);
        List<String> resultC = mic.getDependeeNamesForModel(modelC);
        assertThat(resultC, is(empty()));
    }
}
