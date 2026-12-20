package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange – create a mock Context and a mock ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        // The handler implementation may call mic.getContext(); stub it to return the mock context.
        Mockito.when(mockMic.getContext()).thenReturn(mockContext);

        // Act – invoke the static factory method
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(mockContext, mockMic);

        // Assert – basic contract of the factory method
        assertNotNull("Handler must not be null", handler);
        assertTrue("Handler should be an instance of EventEvaluatorModelHandler",
                handler instanceof EventEvaluatorModelHandler);

        // Verify that the handler knows the correct model and component classes
        assertEquals("Model class must be EventEvaluatorModel",
                EventEvaluatorModel.class, handler.getModelClass());
        assertEquals("Component class must be EventEvaluator",
                EventEvaluator.class, handler.getComponentClass());

        // Verify that the handler has a non‑null Action of the expected inner type
        Action action = handler.getAction();
        assertNotNull("Action must not be null", action);
        assertEquals("Action must be EventEvaluatorModelHandler.EventEvaluatorAction",
                EventEvaluatorModelHandler.EventEvaluatorAction.class, action.getClass());

        // Verify that the context stored in the handler is the one we supplied
        assertEquals("Handler context must be the supplied context",
                mockContext, handler.getContext());
    }
}
