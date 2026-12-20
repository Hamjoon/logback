package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.OptionHelper;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class ModelInterpretationContext_getDependeeNamesForModel_24_STest {

    @Test
    public void testGetDependeeNamesForModel() {
        // Set up the required Logback infrastructure
        Context context = new ContextBase();
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        BeanDescriptionCache beanCache = new BeanDescriptionCache();
        OptionHelper optionHelper = new OptionHelper();

        // Create the interpretation context under test
        ModelInterpretationContext mic = new ModelInterpretationContext(
                context, registry, beanCache, optionHelper);

        // Mock a Model instance – the only contract we need is getModelName()
        Model model = Mockito.mock(Model.class);
        Mockito.when(model.getModelName()).thenReturn("myModel");

        // Initially there should be no dependee names for the model
        List<String> initiallyEmpty = mic.getDependeeNamesForModel(model);
        assertTrue("Expected no dependee names initially", initiallyEmpty.isEmpty());

        // Register two dependee names for the same model
        mic.addModelDependee(model, "firstDep");
        mic.addModelDependee(model, "secondDep");

        // Retrieve the list and verify its contents and order
        List<String> depNames = mic.getDependeeNamesForModel(model);
        assertThat("Dependee names should be returned in registration order",
                depNames, contains("firstDep", "secondDep"));
    }
}
