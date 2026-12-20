package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelInterpretationContext_12_STest {

    /**
     * Subclass that exposes the protected {@code buildModelInterpretationContext}
     * method for testing.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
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

        // Assert: retrieve the created ModelInterpretationContext via reflection
        Field micField = GenericXMLConfigurator.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        ModelInterpretationContext mic = (ModelInterpretationContext) micField.get(configurator);

        assertNotNull("ModelInterpretationContext should be created", mic);
        assertSame("The Context should be the one supplied to the configurator", mockContext, mic.getContext());

        // Verify that the rule store is a SimpleRuleStore
        assertTrue("RuleStore should be an instance of SimpleRuleStore",
                mic.getRuleStore() instanceof SimpleRuleStore);

        // Verify that the nested component registry is a DefaultNestedComponentRegistry
        assertTrue("NestedComponentRegistry should be an instance of DefaultNestedComponentRegistry",
                mic.getNestedComponentRegistry() instanceof DefaultNestedComponentRegistry);

        // Verify that the element path is initialized (non‑null)
        assertNotNull("ElementPath should be initialized", mic.getElementPath());

        // Verify that the model processor is a DefaultProcessor
        assertTrue("ModelProcessor should be an instance of DefaultProcessor",
                mic.getModelProcessor() instanceof DefaultProcessor);
    }
}
