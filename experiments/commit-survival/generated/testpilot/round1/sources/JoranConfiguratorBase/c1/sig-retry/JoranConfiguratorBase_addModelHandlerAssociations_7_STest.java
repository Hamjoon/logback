package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import ch.qos.logback.core.model.processor.SiftModelHandler;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.function.BiConsumer;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_addModelHandlerAssociations_7_STest {

    /**
     * Helper subclass that makes the protected {@code addModelHandlerAssociations}
     * method visible for the test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        void exposeAddModelHandlerAssociations(DefaultProcessor dp) {
            super.addModelHandlerAssociations(dp);
        }
    }

    /**
     * Verifies that {@code JoranConfiguratorBase#addModelHandlerAssociations}
     * registers the expected model‑handler pairs in a {@link DefaultProcessor}.
     */
    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // Arrange: create the objects required by DefaultProcessor's constructor
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context, null);
        DefaultProcessor processor = new DefaultProcessor(context, mic);
        TestConfigurator configurator = new TestConfigurator();

        // Act
        configurator.exposeAddModelHandlerAssociations(processor);

        // Helper to fetch a handler via reflection (the method exists in the real
        // Logback source, but we guard against its absence to keep the test robust).
        Method getHandlerMethod;
        try {
            getHandlerMethod = DefaultProcessor.class.getMethod("getModelHandler", Class.class);
        } catch (NoSuchMethodException ignored) {
            getHandlerMethod = null;
        }

        // Assertion helper
        BiConsumer<Class<?>, Class<?>> assertHandler = (modelClass, expectedHandlerClass) -> {
            try {
                Object handler;
                if (getHandlerMethod != null) {
                    handler = getHandlerMethod.invoke(processor, modelClass);
                } else {
                    // Direct field access – the map is named "modelHandlerMap" in the
                    // Logback implementation.
                    java.lang.reflect.Field mapField = DefaultProcessor.class.getDeclaredField("modelHandlerMap");
                    mapField.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Map<Class<?>, Object> map = (Map<Class<?>, Object>) mapField.get(processor);
                    handler = map.get(modelClass);
                }
                assertNotNull("Handler for " + modelClass.getSimpleName() + " should not be null", handler);
                assertTrue("Handler for " + modelClass.getSimpleName() + " should be instance of "
                                + expectedHandlerClass.getSimpleName(),
                        expectedHandlerClass.isInstance(handler));
            } catch (Exception e) {
                fail("Failed to retrieve handler for " + modelClass.getSimpleName() + ": " + e);
            }
        };

        // Verify a representative set of associations
        assertHandler.accept(PropertyModel.class, PropertyModelHandler.class);
        assertHandler.accept(TimestampModel.class, TimestampModelHandler.class);
        assertHandler.accept(DefineModel.class, DefineModelHandler.class);
        assertHandler.accept(ImportModel.class, ImportModelHandler.class);
        assertHandler.accept(ShutdownHookModel.class, ShutdownHookModelHandler.class);
        assertHandler.accept(SequenceNumberGeneratorModel.class, SequenceNumberGeneratorModelHandler.class);
        assertHandler.accept(EventEvaluatorModel.class, EventEvaluatorModelHandler.class);
        assertHandler.accept(StatusListenerModel.class, StatusListenerModelHandler.class);
        assertHandler.accept(SiftModel.class, SiftModelHandler.class);
        assertHandler.accept(ImplicitModel.class, ImplicitModelHandler.class);
        assertHandler.accept(IfModel.class, IfModelHandler.class);
        assertHandler.accept(ThenModel.class, ThenModelHandler.class);
        assertHandler.accept(ElseModel.class, ElseModelHandler.class);
    }
}
