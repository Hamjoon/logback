package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_getModelInterpretationContext_1_STest {

    @Test
    public void testGetModelInterpretationContext() {
        // Arrange: create a configurator with a mocked Context
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Act: obtain the ModelInterpretationContext
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();

        // Assert: the returned object and its internal components are correctly initialised
        assertNotNull("ModelInterpretationContext must not be null", mic);
        assertNotNull("Model must be created", mic.getModel());
        assertNotNull("SaxEventInterpretationContext must be created", mic.getInterpretationContext());

        SaxEventInterpretationContext sic = mic.getInterpretationContext();
        assertNotNull("SaxEventInterpreter must be present", sic.getInterpreter());

        SaxEventInterpreter interpreter = sic.getInterpreter();
        assertTrue("RuleStore should be a SimpleRuleStore",
                interpreter.getRuleStore() instanceof SimpleRuleStore);
        assertTrue("NestedComponentRegistry should be a DefaultNestedComponentRegistry",
                interpreter.getNestedComponentRegistry() instanceof DefaultNestedComponentRegistry);

        assertNotNull("Processor must be created", mic.getProcessor());
        assertTrue("Processor should be a DefaultProcessor",
                mic.getProcessor() instanceof DefaultProcessor);
    }
}
