package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EventEvaluatorModelHandler_postHandle_4_STest {

    /**
     * A minimal {@link EventEvaluator} implementation that records whether {@link #start()}
     * has been invoked.  It is used to verify that {@code EventEvaluatorModelHandler#postHandle}
     * correctly instantiates, starts and registers the evaluator in the {@link Context}.
     */
    public static class DummyEvaluator implements EventEvaluator {

        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public boolean evaluate(Object event) {
            return false;
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the Joran interpretation context and its underlying Logback context.
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.getContext()).thenReturn(mockContext);

        // Build a model that refers to the DummyEvaluator class.
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("myDummyEval");
        // the setter name in the current Logback version is setClassName
        model.setClassName(DummyEvaluator.class.getName());

        // The handler needs the Logback Context in its constructor.
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(mockContext);

        // ----- act -----------------------------------------------------------
        handler.postHandle(mockMic, model);

        // ----- assert ---------------------------------------------------------
        // Capture the object that the handler attempted to store in the context.
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mockContext).putObject(eq("myDummyEval"), captor.capture());

        Object stored = captor.getValue();
        assertNotNull("The evaluator should have been stored in the context", stored);
        assertTrue("Stored object must be an instance of DummyEvaluator", stored instanceof DummyEvaluator);

        DummyEvaluator evaluator = (DummyEvaluator) stored;
        assertTrue("The evaluator's start() method should have been called", evaluator.isStarted());
    }
}
