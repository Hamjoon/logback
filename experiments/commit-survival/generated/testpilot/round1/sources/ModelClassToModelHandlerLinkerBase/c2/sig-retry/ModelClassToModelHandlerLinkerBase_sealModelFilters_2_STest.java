package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.sift.SiftModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the protected {@code sealModelFilters(DefaultProcessor)} method of
 * {@link ModelClassToModelHandlerLinkerBase}. The test verifies that the
 * {@link DefaultProcessor} receives the expected model‑class → handler mappings
 * after the method is invoked.
 */
public class ModelClassToModelHandlerLinkerBase_sealModelFilters_2_STest {

    @Test
    public void testSealModelFilters() throws Exception {
        // Arrange: create a Context and the objects that require it.
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefaultProcessor processor = new DefaultProcessor(context, mic);

        // ModelClassToModelHandlerLinkerBase is not abstract, but we create an
        // anonymous subclass to be safe in case future versions add abstract members.
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(context) {
            // No additional behaviour required for this test.
        };

        // Act: invoke the protected method (accessible because we are in a subclass).
        linker.sealModelFilters(processor);

        // Assert: inspect the internal map of the processor via reflection.
        Field mapField = DefaultProcessor.class.getDeclaredField("modelHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> modelHandlerMap = (Map<Class<?>, Object>) mapField.get(processor);

        assertNotNull("The model‑handler map must not be null", modelHandlerMap);

        // Spot‑check a representative set of mappings.
        assertThat("DefineModel must be registered",
                modelHandlerMap.keySet(), Matchers.hasItem(DefineModel.class));
        assertThat("DefineModel must be linked to DefineModelHandler",
                modelHandlerMap.get(DefineModel.class), Matchers.instanceOf(DefineModelHandler.class));

        assertThat("IncludeModel must be registered",
                modelHandlerMap.keySet(), Matchers.hasItem(IncludeModel.class));
        assertThat("IncludeModel must be linked to NOPModelHandler",
                modelHandlerMap.get(IncludeModel.class), Matchers.instanceOf(NOPModelHandler.class));

        assertThat("SiftModel must be registered",
                modelHandlerMap.keySet(), Matchers.hasItem(SiftModel.class));
        assertThat("SiftModel must be linked to SiftModelHandler",
                modelHandlerMap.get(SiftModel.class), Matchers.instanceOf(SiftModelHandler.class));

        // Additional sanity checks for a few other model types.
        assertThat("IfModel must be registered",
                modelHandlerMap.keySet(), Matchers.hasItem(IfModel.class));
        assertThat("IfModel must be linked to IfModelHandler",
                modelHandlerMap.get(IfModel.class), Matchers.instanceOf(IfModelHandler.class));

        assertThat("TimestampModel must be registered",
                modelHandlerMap.keySet(), Matchers.hasItem(TimestampModel.class));
        assertThat("TimestampModel must be linked to TimestampModelHandler",
                modelHandlerMap.get(TimestampModel.class), Matchers.instanceOf(TimestampModelHandler.class));
    }
}
