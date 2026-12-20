package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelInterpretationContext_11_STest {

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a configurator instance
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();

        // Mock a Context – the configurator inherits ContextAwareBase which
        // stores the context in a protected field.
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Prepare a RuleStore instance and inject it via reflection because
        // GenericXMLConfigurator does not expose a public setter.
        RuleStore ruleStore = new SimpleRuleStore();
        Field ruleStoreField = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
        ruleStoreField.setAccessible(true);
        ruleStoreField.set(configurator, ruleStore);

        // Act ----------------------------------------------------------------
        // Invoke the protected buildModelInterpretationContext() method.
        Method buildMethod = GenericXMLConfigurator.class
                .getDeclaredMethod("buildModelInterpretationContext");
        buildMethod.setAccessible(true);
        buildMethod.invoke(configurator);

        // Assert -------------------------------------------------------------
        // Retrieve the private ModelInterpretationContext field.
        Field micField = GenericXMLConfigurator.class
                .getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object micObj = micField.get(configurator);
        assertNotNull("ModelInterpretationContext should have been created", micObj);
        assertTrue("Field should be of type ModelInterpretationContext",
                micObj instanceof ModelInterpretationContext);

        ModelInterpretationContext mic = (ModelInterpretationContext) micObj;

        // Verify that the context injected earlier is the one stored inside MIC.
        assertSame("Context should be propagated to ModelInterpretationContext",
                mockContext, mic.getContext());

        // Verify that the RuleStore we injected is the one used by MIC.
        assertSame("RuleStore should be propagated to ModelInterpretationContext",
                ruleStore, mic.getRuleStore());

        // Verify that a DefaultProcessor (the default model processor) is set.
        assertNotNull("ModelProcessor should not be null", mic.getModelProcessor());
        assertTrue("ModelProcessor should be an instance of DefaultProcessor",
                mic.getModelProcessor() instanceof DefaultProcessor);

        // Verify that the nested component registry is the default one.
        assertNotNull("NestedComponentRegistry should not be null",
                mic.getNestedComponentRegistry());
        assertTrue("NestedComponentRegistry should be a DefaultNestedComponentRegistry",
                mic.getNestedComponentRegistry() instanceof DefaultNestedComponentRegistry);
    }
}
