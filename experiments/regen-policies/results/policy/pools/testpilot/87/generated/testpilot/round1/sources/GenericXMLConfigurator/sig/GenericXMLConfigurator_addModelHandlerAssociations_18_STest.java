package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.ConfigurationEvent;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Test for {@link GenericXMLConfigurator#addModelHandlerAssociations(DefaultProcessor)}.
 *
 * The protected method is exercised via a small public wrapper subclass.
 * The test verifies that a set of well‑known model classes obtain a non‑null
 * handler after the association method is invoked.
 */
public class GenericXMLConfigurator_addModelHandlerAssociations_18_STest {

    /**
     * A thin subclass that makes the protected {@code addModelHandlerAssociations}
     * method visible for the test.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        void exposeAddModelHandlerAssociations(DefaultProcessor dp) {
            super.addModelHandlerAssociations(dp);
        }
    }

    @Test
    public void testAddModelHandlerAssociations() throws JoranException {
        // Arrange – create the objects we need
        TestableConfigurator configurator = new TestableConfigurator();
        DefaultProcessor processor = new DefaultProcessor();

        // Act – invoke the protected method via the public wrapper
        configurator.exposeAddModelHandlerAssociations(processor);

        // Assert – each of the model types that GenericXMLConfigurator knows about
        // must now have a handler registered in the processor.
        assertNotNull("Handler for ModelInterpretationContext should be registered",
                processor.getHandler(ModelInterpretationContext.class));
        assertNotNull("Handler for SaxEvent should be registered",
                processor.getHandler(SaxEvent.class));
        assertNotNull("Handler for ConfigurationEvent should be registered",
                processor.getHandler(ConfigurationEvent.class));
        assertNotNull("Handler for ElementPath should be registered",
                processor.getHandler(ElementPath.class));
        assertNotNull("Handler for DefaultNestedComponentRegistry should be registered",
                processor.getHandler(DefaultNestedComponentRegistry.class));
        assertNotNull("Handler for RuleStore should be registered",
                processor.getHandler(RuleStore.class));
        assertNotNull("Handler for SimpleRuleStore should be registered",
                processor.getHandler(SimpleRuleStore.class));
        assertNotNull("Handler for ConfigurationWatchListUtil should be registered",
                processor.getHandler(ConfigurationWatchListUtil.class));
        assertNotNull("Handler for StatusUtil should be registered",
                processor.getHandler(StatusUtil.class));
        assertNotNull("Handler for ErrorCodes should be registered",
                processor.getHandler(ErrorCodes.class));
        assertNotNull("Handler for Context should be registered",
                processor.getHandler(Context.class));
    }
}
