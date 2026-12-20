package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_addModelHandlerAssociations_17_STest {

    /**
     * Subclass that makes the protected {@code addModelHandlerAssociations}
     * method visible for the test and provides a concrete implementation of the
     * abstract {@code setImplicitRuleSupplier} method required by
     * {@link GenericXMLConfigurator}.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier is needed for this test.
        }

        void invokeAddModelHandlerAssociations(DefaultProcessor processor) {
            // The method we want to test is protected, so we can call it directly.
            super.addModelHandlerAssociations(processor);
        }
    }

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // Arrange – create a fresh processor and configurator.
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefaultProcessor processor = new DefaultProcessor(context, mic);
        TestableConfigurator configurator = new TestableConfigurator();

        // Act – invoke the method under test.
        configurator.invokeAddModelHandlerAssociations(processor);

        // Assert – the processor must now contain a non‑empty map of model‑handler
        // associations and at least the generic Model class must be registered.
        // The map is a private field called "modelHandlerAssociations".
        Field mapField = DefaultProcessor.class.getDeclaredField("modelHandlerAssociations");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ?> handlerMap =
                (Map<Class<? extends Model>, ?>) mapField.get(processor);

        assertNotNull("Handler map should not be null", handlerMap);
        assertFalse("Handler map should contain at least one entry", handlerMap.isEmpty());

        // The generic Model class is always registered by the configurator.
        assertTrue("Handler map should contain an entry for Model.class",
                handlerMap.containsKey(Model.class));

        // The associated handler must be non‑null.
        assertNotNull("Handler for Model.class must not be null", handlerMap.get(Model.class));
    }
}
