package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelInterpretationContext_12_STest {

    /**
     * Sub‑class that makes the protected {@code buildModelInterpretationContext()}
     * method visible for the test and provides a no‑op implementation of the
     * abstract {@code setImplicitRuleSupplier} method.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op – the test does not need any implicit rule handling.
        }

        void invokeBuild() {
            super.buildModelInterpretationContext();
        }
    }

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // --------------------------------------------------------------
        // Arrange – a mock Context is sufficient for the configurator.
        // --------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(mockContext);

        // --------------------------------------------------------------
        // Act – invoke the protected method via the subclass helper.
        // --------------------------------------------------------------
        configurator.invokeBuild();

        // --------------------------------------------------------------
        // Verify that the configurator now holds a non‑null ModelInterpretationContext.
        // --------------------------------------------------------------
        Field micField = GenericXMLConfigurator.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object micObj = micField.get(configurator);
        assertNotNull("modelInterpretationContext should not be null", micObj);

        // Load the ModelInterpretationContext class reflectively (avoids a compile‑time dependency).
        Class<?> micClass = Class.forName("ch.qos.logback.core.joran.spi.ModelInterpretationContext");
        assertTrue("modelInterpretationContext should be a ModelInterpretationContext",
                micClass.isInstance(micObj));

        // --------------------------------------------------------------
        // Verify that a SimpleRuleStore has been created and stored.
        // --------------------------------------------------------------
        Field ruleStoreField = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
        ruleStoreField.setAccessible(true);
        Object rsObj = ruleStoreField.get(configurator);
        assertNotNull("ruleStore should not be null", rsObj);
        assertTrue("ruleStore should be a SimpleRuleStore", rsObj instanceof SimpleRuleStore);
        RuleStore ruleStore = (RuleStore) rsObj;

        // --------------------------------------------------------------
        // Verify that a DefaultNestedComponentRegistry has been created.
        // --------------------------------------------------------------
        Field ncrField = GenericXMLConfigurator.class.getDeclaredField("nestedComponentRegistry");
        ncrField.setAccessible(true);
        Object ncrObj = ncrField.get(configurator);
        assertNotNull("nestedComponentRegistry should not be null", ncrObj);
        assertTrue("nestedComponentRegistry should be a DefaultNestedComponentRegistry",
                ncrObj instanceof DefaultNestedComponentRegistry);
        DefaultNestedComponentRegistry ncr = (DefaultNestedComponentRegistry) ncrObj;

        // --------------------------------------------------------------
        // Verify that the ModelInterpretationContext references the same
        // RuleStore and NestedComponentRegistry that the configurator created.
        // --------------------------------------------------------------
        Field micRuleStoreField = micClass.getDeclaredField("ruleStore");
        micRuleStoreField.setAccessible(true);
        Object micRuleStore = micRuleStoreField.get(micObj);
        assertSame("ModelInterpretationContext should use the configurator's RuleStore",
                ruleStore, micRuleStore);

        Field micNcrField = micClass.getDeclaredField("nestedComponentRegistry");
        micNcrField.setAccessible(true);
        Object micNcr = micNcrField.get(micObj);
        assertSame("ModelInterpretationContext should use the configurator's NestedComponentRegistry",
                ncr, micNcr);

        // --------------------------------------------------------------
        // Verify that a DefaultProcessor has been attached to the context.
        // --------------------------------------------------------------
        Field processorField = micClass.getDeclaredField("processor");
        processorField.setAccessible(true);
        Object processor = processorField.get(micObj);
        assertNotNull("processor should not be null", processor);
        assertTrue("processor should be a DefaultProcessor", processor instanceof DefaultProcessor);
    }
}
