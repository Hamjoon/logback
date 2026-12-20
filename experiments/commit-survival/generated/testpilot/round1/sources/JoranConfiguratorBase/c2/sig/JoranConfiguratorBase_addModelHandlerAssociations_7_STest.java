package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.sift.SiftModelHandler;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_addModelHandlerAssociations_7_STest {

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // Create a concrete instance of JoranConfiguratorBase (it is not abstract in the current Logback version)
        JoranConfiguratorBase configurator = new JoranConfiguratorBase();

        // Create a fresh DefaultProcessor
        DefaultProcessor processor = new DefaultProcessor();

        // Invoke the protected method via reflection
        Method addMethod = JoranConfiguratorBase.class
                .getDeclaredMethod("addModelHandlerAssociations", DefaultProcessor.class);
        addMethod.setAccessible(true);
        addMethod.invoke(configurator, processor);

        // Access the internal map that holds model‑handler associations
        Field mapField = DefaultProcessor.class.getDeclaredField("modelHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> modelHandlerMap = (Map<Class<?>, Object>) mapField.get(processor);

        // Verify that the map contains the expected associations
        assertNotNull("modelHandlerMap should not be null", modelHandlerMap);
        assertEquals("Unexpected number of model‑handler entries",
                13, modelHandlerMap.size());

        // Helper to assert a single entry
        assertHandler(IfModel.class, IfModelHandler.class, modelHandlerMap);
        assertHandler(ThenModel.class, ThenModelHandler.class, modelHandlerMap);
        assertHandler(ElseModel.class, ElseModelHandler.class, modelHandlerMap);
        assertHandler(ImportModel.class, ImportModelHandler.class, modelHandlerMap);
        assertHandler(ShutdownHookModel.class, ShutdownHookModelHandler.class, modelHandlerMap);
        assertHandler(SequenceNumberGeneratorModel.class, SequenceNumberGeneratorModelHandler.class, modelHandlerMap);
        assertHandler(EventEvaluatorModel.class, EventEvaluatorModelHandler.class, modelHandlerMap);
        assertHandler(DefineModel.class, DefineModelHandler.class, modelHandlerMap);
        assertHandler(PropertyModel.class, PropertyModelHandler.class, modelHandlerMap);
        assertHandler(TimestampModel.class, TimestampModelHandler.class, modelHandlerMap);
        assertHandler(StatusListenerModel.class, StatusListenerModelHandler.class, modelHandlerMap);
        assertHandler(ImplicitModel.class, ImplicitModelHandler.class, modelHandlerMap);
        assertHandler(SiftModel.class, SiftModelHandler.class, modelHandlerMap);
    }

    private void assertHandler(Class<?> modelClass, Class<?> expectedHandlerClass,
                               Map<Class<?>, Object> map) {
        Object handler = map.get(modelClass);
        assertNotNull("Handler for " + modelClass.getSimpleName() + " should be registered", handler);
        assertEquals("Handler type mismatch for " + modelClass.getSimpleName(),
                expectedHandlerClass, handler.getClass());
    }
}
