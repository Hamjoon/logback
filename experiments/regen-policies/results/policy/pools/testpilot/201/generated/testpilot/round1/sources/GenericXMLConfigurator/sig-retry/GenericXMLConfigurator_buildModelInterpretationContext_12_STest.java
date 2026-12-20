package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelInterpretationContext_12_STest {

    /**
     * Subclass that exposes the protected {@code buildModelInterpretationContext}
     * method for testing and provides a no‑op implementation of the abstract
     * {@code setImplicitRuleSupplier} method.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter supplier) {
            // no‑op for the purpose of the test
        }

        void invokeBuild() {
            super.buildModelInterpretationContext();
        }
    }

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // Arrange: create configurator and inject a mock Context
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Act: invoke the protected method
        configurator.invokeBuild();

        // Assert: retrieve the created InterpretationContext via reflection
        Field micField = GenericXMLConfigurator.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object micObj = micField.get(configurator);
        assertNotNull("InterpretationContext should be created", micObj);
        assertTrue("InterpretationContext should be of expected type",
                micObj instanceof InterpretationContext);
        InterpretationContext mic = (InterpretationContext) micObj;

        // Verify the Context that was supplied
        assertSame("The Context should be the one supplied to the configurator",
                mockContext, mic.getContext());

        // Verify that the rule store is a SimpleRuleStore
        assertTrue("RuleStore should be an instance of SimpleRuleStore",
                mic.getRuleStore() instanceof SimpleRuleStore);

        // Verify that the nested component registry is a DefaultNestedComponentRegistry
        assertTrue("NestedComponentRegistry should be an instance of DefaultNestedComponentRegistry",
                mic.getNestedComponentRegistry() instanceof DefaultNestedComponentRegistry);

        // Verify that the element path is initialized (non‑null)
        assertNotNull("ElementPath should be initialized", mic.getElementPath());

        // Verify that the model processor is a DefaultProcessor (if present)
        // The getModelProcessor method exists only in newer Logback versions.
        // Use reflection to avoid compilation failures on older versions.
        try {
            Object processor = mic.getClass()
                    .getMethod("getModelProcessor")
                    .invoke(mic);
            assertTrue("ModelProcessor should be an instance of DefaultProcessor",
                    processor instanceof DefaultProcessor);
        } catch (NoSuchMethodException ignored) {
            // Method not present – acceptable for older Logback versions.
        }
    }
}
