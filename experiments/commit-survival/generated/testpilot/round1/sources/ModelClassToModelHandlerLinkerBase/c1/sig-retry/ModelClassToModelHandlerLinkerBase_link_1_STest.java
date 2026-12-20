package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.Context;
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
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests that {@link ModelClassToModelHandlerLinkerBase#link(DefaultProcessor)} registers
 * the correct {@code ModelHandler} implementation for each model class.
 */
public class ModelClassToModelHandlerLinkerBase_link_1_STest {

    @Test
    public void testLink() {
        // Arrange – a mock DefaultProcessor that will capture the registrations
        DefaultProcessor processor = mock(DefaultProcessor.class);

        // ModelClassToModelHandlerLinkerBase requires a Context in its constructor.
        // We provide a mock Context.
        Context mockContext = mock(Context.class);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(mockContext) {};

        // Act – perform the linking
        linker.link(processor);

        // Capture the arguments passed to addModelHandler(...)
        ArgumentCaptor<Class<?>> classCaptor = ArgumentCaptor.forClass(Class.class);
        ArgumentCaptor<Object> handlerCaptor = ArgumentCaptor.forClass(Object.class);
        verify(processor, atLeastOnce()).addModelHandler(classCaptor.capture(), handlerCaptor.capture());

        // Build the expected mapping from model class to handler class
        Map<Class<?>, Class<?>> expected = new HashMap<>();
        expected.put(DefineModel.class, DefineModelHandler.class);
        expected.put(EventEvaluatorModel.class, EventEvaluatorModelHandler.class);
        expected.put(ImplicitModel.class, ImplicitModelHandler.class);
        expected.put(ImportModel.class, ImportModelHandler.class);
        // IncludeModel, ParamModel and a few others are handled by a no‑op handler
        expected.put(IncludeModel.class, NOPModelHandler.class);
        expected.put(ParamModel.class, NOPModelHandler.class);
        expected.put(PropertyModel.class, PropertyModelHandler.class);
        expected.put(SequenceNumberGeneratorModel.class, SequenceNumberGeneratorModelHandler.class);
        expected.put(SerializeModelModel.class, SerializeModelModelHandler.class);
        expected.put(ShutdownHookModel.class, ShutdownHookModelHandler.class);
        expected.put(SiftModel.class, SiftModelHandler.class);
        expected.put(StatusListenerModel.class, StatusListenerModelHandler.class);
        expected.put(TimestampModel.class, TimestampModelHandler.class);
        expected.put(ElseModel.class, ElseModelHandler.class);
        expected.put(IfModel.class, IfModelHandler.class);
        expected.put(ThenModel.class, ThenModelHandler.class);

        // Verify that each expected model class was registered with a handler of the correct type
        for (Map.Entry<Class<?>, Class<?>> entry : expected.entrySet()) {
            Class<?> modelClass = entry.getKey();
            Class<?> handlerClass = entry.getValue();

            // Find the captured handler for this model class
            boolean found = false;
            for (int i = 0; i < classCaptor.getAllValues().size(); i++) {
                if (modelClass.equals(classCaptor.getAllValues().get(i))) {
                    Object handler = handlerCaptor.getAllValues().get(i);
                    assertNotNull("Handler for " + modelClass.getSimpleName() + " should not be null", handler);
                    assertTrue("Handler for " + modelClass.getSimpleName() + " should be instance of "
                                    + handlerClass.getSimpleName(),
                            handlerClass.isInstance(handler));
                    found = true;
                    break;
                }
            }
            assertTrue("Model class " + modelClass.getSimpleName() + " was not registered", found);
        }

        // Finally, ensure that no unexpected registrations occurred
        assertEquals("Unexpected number of model‑handler registrations",
                expected.size(), classCaptor.getAllValues().size());
    }
}
