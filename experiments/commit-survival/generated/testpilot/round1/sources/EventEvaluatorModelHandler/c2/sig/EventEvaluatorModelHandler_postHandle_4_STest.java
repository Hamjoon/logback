package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_postHandle_4_STest {

    /**
     * A minimal {@link EventEvaluator} implementation that records whether {@link #start()}
     * has been invoked.  It is used to verify that {@code EventEvaluatorModelHandler#postHandle}
     * correctly instantiates, starts and registers the evaluator in the {@link Context}.
     */
    public static class DummyEvaluator extends EventEvaluator {
        boolean started = false;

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
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockMic.getContext()).thenReturn(mockContext);

        // Build a model that refers to the DummyEvaluator class.
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("myDummyEval");
        model.setClass(DummyEvaluator.class.getName());

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();

        // ----- act -----------------------------------------------------------
        handler.postHandle(mockMic, model);

        // ----- assert ---------------------------------------------------------
        // Capture the object that the handler attempted to store in the context.
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockContext).putObject(Mockito.eq("myDummyEval"), captor.capture());

        Object stored = captor.getValue();
        assertNotNull("The evaluator should have been stored in the context", stored);
        assertTrue("Stored object must be an instance of DummyEvaluator", stored instanceof DummyEvaluator);

        DummyEvaluator evaluator = (DummyEvaluator) stored;
        assertTrue("The evaluator's start() method should have been called", evaluator.started);
    }
}
