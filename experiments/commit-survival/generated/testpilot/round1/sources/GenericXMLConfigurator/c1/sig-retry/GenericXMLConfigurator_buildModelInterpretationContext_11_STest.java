package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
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
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Create a *real‑method* mock of the abstract configurator.
        GenericXMLConfigurator configurator =
                Mockito.mock(GenericXMLConfigurator.class, Mockito.CALLS_REAL_METHODS);

        // Mock a Context – the configurator inherits ContextAwareBase which
        // stores the context in a protected field.
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Prepare a RuleStore instance (its constructor needs a Context) and
        // inject it via reflection because GenericXMLConfigurator does not expose
        // a public setter.
        RuleStore ruleStore = new SimpleRuleStore(mockContext);
        Field ruleStoreField = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
        ruleStoreField.setAccessible(true);
        ruleStoreField.set(configurator, ruleStore);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        // Invoke the protected buildModelInterpretationContext() method.
        Method buildMethod = GenericXMLConfigurator.class
                .getDeclaredMethod("buildModelInterpretationContext");
        buildMethod.setAccessible(true);
        buildMethod.invoke(configurator);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Retrieve the private ModelInterpretationContext field.
        Field micField = GenericXMLConfigurator.class
                .getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object micObj = micField.get(configurator);
        assertNotNull("ModelInterpretationContext should have been created", micObj);

        // The concrete class name should contain “ModelInterpretationContext”.
        assertTrue("Field should hold a ModelInterpretationContext instance",
                micObj.getClass().getSimpleName().contains("ModelInterpretationContext"));

        // ---- verify stored Context ---------------------------------
        Method getContextMethod = micObj.getClass().getMethod("getContext");
        Object ctxFromMic = getContextMethod.invoke(micObj);
        assertSame("Context should be propagated to ModelInterpretationContext",
                mockContext, ctxFromMic);

        // ---- verify stored RuleStore -------------------------------
        Method getRuleStoreMethod = micObj.getClass().getMethod("getRuleStore");
        Object rsFromMic = getRuleStoreMethod.invoke(micObj);
        assertSame("RuleStore should be propagated to ModelInterpretationContext",
                ruleStore, rsFromMic);

        // ---- verify ModelProcessor ---------------------------------
        Method getModelProcessorMethod = micObj.getClass().getMethod("getModelProcessor");
        Object processor = getModelProcessorMethod.invoke(micObj);
        assertNotNull("ModelProcessor should not be null", processor);
        assertTrue("ModelProcessor should be an instance of DefaultProcessor",
                processor instanceof DefaultProcessor);

        // ---- verify NestedComponentRegistry ------------------------
        Method getNestedComponentRegistryMethod =
                micObj.getClass().getMethod("getNestedComponentRegistry");
        Object registry = getNestedComponentRegistryMethod.invoke(micObj);
        assertNotNull("NestedComponentRegistry should not be null", registry);
        assertTrue("NestedComponentRegistry should be a DefaultNestedComponentRegistry",
                registry instanceof DefaultNestedComponentRegistry);
    }
}
