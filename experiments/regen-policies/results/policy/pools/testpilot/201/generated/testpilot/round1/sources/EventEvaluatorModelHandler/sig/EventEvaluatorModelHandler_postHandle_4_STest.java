package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EventEvaluatorModelHandler_postHandle_4_STest {

    /**
     * Dummy {@link EventEvaluator} implementation that also implements {@link LifeCycle}
     * so we can verify that the handler correctly sets the context and starts the
     * evaluator.
     */
    public static class DummyEvaluator implements EventEvaluator, LifeCycle {
        private Context context;
        private boolean started = false;

        @Override
        public boolean evaluate(Object event) {
            return false;
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        @Override
        public boolean isStarted() {
            return this.started;
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Build a model that points to our DummyEvaluator class
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClazz(DummyEvaluator.class.getName());
        model.setName("myDummyEval");

        // Mock the Joran infrastructure
        Context mockContext = mock(Context.class);
        InterpretationContext mockInterpContext = mock(InterpretationContext.class);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.getContext()).thenReturn(mockContext);
        when(mockMic.getInterpretationContext()).thenReturn(mockInterpContext);

        // The handler under test
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();

        // ----- act -----------------------------------------------------------
        handler.postHandle(mockMic, model);

        // ----- assert ---------------------------------------------------------
        // Capture the object that the handler registers with the interpretation context
        ArgumentCaptor<Object> objectCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockInterpContext).addObject(eq("myDummyEval"), objectCaptor.capture());

        Object registered = objectCaptor.getValue();
        assertTrue("Registered object should be an EventEvaluator", registered instanceof EventEvaluator);
        assertTrue("Registered object should be our DummyEvaluator", registered instanceof DummyEvaluator);

        DummyEvaluator dummy = (DummyEvaluator) registered;
        // Verify that the context was injected
        assertSame("Context should be injected into the evaluator", mockContext, dummy.getContext());
        // Verify that the evaluator was started (LifeCycle.start() called)
        assertTrue("Evaluator should have been started", dummy.isStarted());
    }
}
