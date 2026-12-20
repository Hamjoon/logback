package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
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
        // -----------------------------------------------------------------
        // 1️⃣  Create a concrete (anonymous) subclass of the abstract
        //     JoranConfiguratorBase – we only need to implement the single
        //     abstract method addInstanceRules which is irrelevant for this
        //     test.
        // -----------------------------------------------------------------
        JoranConfiguratorBase configurator = new JoranConfiguratorBase() {
            @Override
            protected void addInstanceRules(RuleStore ruleStore) {
                // No rules required for the purpose of this test.
            }
        };

        // -----------------------------------------------------------------
        // 2️⃣  Build a DefaultProcessor – its constructor now requires a
        //     Context and a ModelInterpretationContext.
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context, null);
        DefaultProcessor processor = new DefaultProcessor(context, mic);

        // -----------------------------------------------------------------
        // 3️⃣  Invoke the protected addModelHandlerAssociations method via
        //     reflection.
        // -----------------------------------------------------------------
        Method addMethod = JoranConfiguratorBase.class
                .getDeclaredMethod("addModelHandlerAssociations", DefaultProcessor.class);
        addMethod.setAccessible(true);
        addMethod.invoke(configurator, processor);

        // -----------------------------------------------------------------
        // 4️⃣  Extract the internal map that stores model‑handler pairs.
        // -----------------------------------------------------------------
        Field mapField = DefaultProcessor.class.getDeclaredField("modelHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> modelHandlerMap = (Map<Class<?>, Object>) mapField.get(processor);

        // -----------------------------------------------------------------
        // 5️⃣  Verify the map content.
        // -----------------------------------------------------------------
        assertNotNull("modelHandlerMap should not be null", modelHandlerMap);
        assertEquals("Unexpected number of model‑handler entries",
                13, modelHandlerMap.size());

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
