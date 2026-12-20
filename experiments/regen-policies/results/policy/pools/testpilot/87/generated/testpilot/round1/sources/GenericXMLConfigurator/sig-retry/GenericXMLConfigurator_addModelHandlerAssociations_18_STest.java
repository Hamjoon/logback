package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;

import java.lang.reflect.Method;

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
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpretationContext interpreter) {
            // No‑op implementation – the test does not need any implicit rule handling.
        }

        void exposeAddModelHandlerAssociations(DefaultProcessor dp) {
            super.addModelHandlerAssociations(dp);
        }
    }

    /**
     * Helper that uses reflection to obtain a handler from {@link DefaultProcessor}.
     * Different Logback versions expose the method under different names
     * (e.g. {@code getHandler} or {@code getHandlerFor}). This method tries both.
     */
    private static Object getHandler(DefaultProcessor processor, Class<?> modelClass) {
        try {
            // first try the most common name
            Method m = processor.getClass().getMethod("getHandler", Class.class);
            return m.invoke(processor, modelClass);
        } catch (NoSuchMethodException ignored) {
            // fall back to the alternative name used in some releases
            try {
                Method m = processor.getClass().getMethod("getHandlerFor", Class.class);
                return m.invoke(processor, modelClass);
            } catch (Exception e) {
                throw new RuntimeException("Unable to locate handler method for " + modelClass, e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke handler method for " + modelClass, e);
        }
    }

    @Test
    public void testAddModelHandlerAssociations() throws JoranException {
        // Arrange – create the objects we need
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefaultProcessor processor = new DefaultProcessor(context, mic);
        TestableConfigurator configurator = new TestableConfigurator();

        // Act – invoke the protected method via the public wrapper
        configurator.exposeAddModelHandlerAssociations(processor);

        // Assert – each of the model types that GenericXMLConfigurator knows about
        // must now have a handler registered in the processor.
        assertNotNull("Handler for ModelInterpretationContext should be registered",
                getHandler(processor, ModelInterpretationContext.class));
        assertNotNull("Handler for SaxEvent should be registered",
                getHandler(processor, SaxEvent.class));
        assertNotNull("Handler for ElementPath should be registered",
                getHandler(processor, ElementPath.class));
        assertNotNull("Handler for DefaultNestedComponentRegistry should be registered",
                getHandler(processor, DefaultNestedComponentRegistry.class));
        assertNotNull("Handler for RuleStore should be registered",
                getHandler(processor, RuleStore.class));
        assertNotNull("Handler for SimpleRuleStore should be registered",
                getHandler(processor, SimpleRuleStore.class));
        assertNotNull("Handler for ConfigurationWatchListUtil should be registered",
                getHandler(processor, ConfigurationWatchListUtil.class));
        assertNotNull("Handler for StatusUtil should be registered",
                getHandler(processor, StatusUtil.class));
        assertNotNull("Handler for ErrorCodes should be registered",
                getHandler(processor, ErrorCodes.class));
        assertNotNull("Handler for Context should be registered",
                getHandler(processor, Context.class));
    }
}
