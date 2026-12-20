package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.Context;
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
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@link ModelClassToModelHandlerLinkerBase#link(DefaultProcessor)} method.
 */
public class ModelClassToModelHandlerLinkerBase_link_1_STest {

    @Test
    public void testLink() throws Exception {
        // Arrange – create a processor and give it a (mock) context and MIC
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Act – invoke the linking logic
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(mockContext) {};
        linker.link(processor);

        // Reflectively obtain the internal handler map from DefaultProcessor.
        // The exact field name is not part of the public API, so we locate the first
        // Map‑typed field.
        Field mapField = null;
        for (Field f : processor.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                mapField.setAccessible(true);
                break;
            }
        }
        assertNotNull("Unable to locate the handler map inside DefaultProcessor", mapField);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> handlerMap = (Map<Class<?>, Object>) mapField.get(processor);
        assertNotNull("Handler map should not be null after linking", handlerMap);

        // Assert that a representative subset of model classes are linked to the correct handlers.
        assertThat(handlerMap, Matchers.hasKey(DefineModel.class));
        assertThat(handlerMap.get(DefineModel.class), Matchers.instanceOf(DefineModelHandler.class));

        assertThat(handlerMap, Matchers.hasKey(EventEvaluatorModel.class));
        assertThat(handlerMap.get(EventEvaluatorModel.class), Matchers.instanceOf(EventEvaluatorModelHandler.class));

        assertThat(handlerMap, Matchers.hasKey(ImplicitModel.class));
        assertThat(handlerMap.get(ImplicitModel.class), Matchers.instanceOf(ImplicitModelHandler.class));

        assertThat(handlerMap, Matchers.hasKey(ImportModel.class));
        assertThat(handlerMap.get(ImportModel.class), Matchers.instanceOf(ImportModelHandler.class));

        assertThat(handlerMap, Matchers.hasKey(PropertyModel.class));
        assertThat(handlerMap.get(PropertyModel.class), Matchers.instanceOf(PropertyModelHandler.class));

        assertThat(handlerMap, Matchers.hasKey(IfModel.class));
        assertThat(handlerMap.get(IfModel.class), Matchers.instanceOf(IfModelHandler.class));

        assertThat(handlerMap, Matchers.hasKey(ThenModel.class));
        assertThat(handlerMap.get(ThenModel.class), Matchers.instanceOf(ThenModelHandler.class));

        assertThat(handlerMap, Matchers.hasKey(ElseModel.class));
        assertThat(handlerMap.get(ElseModel.class), Matchers.instanceOf(ElseModelHandler.class));

        assertThat(handlerMap, Matchers.hasKey(SiftModel.class));
        assertThat(handlerMap.get(SiftModel.class), Matchers.instanceOf(SiftModelHandler.class));

        // The linker registers a handler for every known model class; we expect at least the
        // number of model classes imported in this test file.
        int minimumExpectedHandlers = 16; // based on the imports above
        assertTrue("Handler map should contain at least " + minimumExpectedHandlers + " entries",
                handlerMap.size() >= minimumExpectedHandlers);
    }
}
