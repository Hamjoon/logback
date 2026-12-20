package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorModelHandler_handle_3_STest {

    /**
     * Verifies that {@link EventEvaluatorModelHandler#handle(ModelInterpretationContext, Model)}
     * correctly instantiates the class defined in {@link EventEvaluatorModel#getClazz()},
     * starts it when it implements {@link LifeCycle}, and pushes the created instance
     * onto the {@link ModelInterpretationContext}'s object stack.
     */
    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a dummy EventEvaluator implementation that also implements LifeCycle
        class DummyEvaluator implements EventEvaluator, LifeCycle {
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
            public String getName() {
                return "dummy";
            }

            @Override
            public void setName(String name) {
                // no‑op for the test
            }

            @Override
            public boolean evaluate(Object event) {
                return false;
            }
        }

        // model describing the evaluator class to instantiate
        EventEvaluatorModel model = new EventEvaluatorModel();
        // the setter is called setClass (not setClazz) in the current Logback API
        model.setClass(DummyEvaluator.class.getName());

        // mock the interpretation context and its underlying Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(ctx);

        // capture the object that the handler pushes onto the stack
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.doNothing().when(mic).pushObject(pushCaptor.capture());

        // the handler under test – its constructor now requires a Context
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert --------------------------------------------------------
        // verify that pushObject was called exactly once
        Mockito.verify(mic, Mockito.times(1)).pushObject(Mockito.any());

        // the object that was pushed must be an instance of DummyEvaluator
        Object pushed = pushCaptor.getValue();
        assertThat(pushed, instanceOf(DummyEvaluator.class));

        DummyEvaluator evaluator = (DummyEvaluator) pushed;

        // because DummyEvaluator implements LifeCycle, its start() method must have been invoked
        assertTrue("Evaluator should have been started", evaluator.isStarted());
    }
}
