package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EventEvaluatorModelHandler_handle_3_SBTest {

    /**
     * Verify that when a valid class name is supplied in the model,
     * the handler instantiates the evaluator, sets its context and name,
     * and pushes it onto the interpretation context stack.
     */
    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a dummy evaluator class name
        String dummyClassName = DummyEvaluator.class.getName();

        // mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getImport(dummyClassName)).thenReturn(dummyClassName);
        when(mic.subst("myEvaluator")).thenReturn("myEvaluator");

        // mock the EventEvaluatorModel
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(dummyClassName);
        when(model.getName()).thenReturn("myEvaluator");

        // mock the Context that will be injected into the evaluator
        Context context = mock(Context.class);

        // create the handler and inject the mocked Context via reflection
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();
        java.lang.reflect.Field ctxField = EventEvaluatorModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, context);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert --------------------------------------------------------
        // capture the object that was pushed onto the stack
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mic, times(1)).pushObject(captor.capture());

        Object pushed = captor.getValue();
        assertTrue("Pushed object should be an EventEvaluator", pushed instanceof EventEvaluator);

        // verify that the evaluator received the correct context and name
        DummyEvaluator evaluator = (DummyEvaluator) pushed;
        assertSame("Context should be the one injected into the handler", context, evaluator.getContext());
        assertEquals("Evaluator name should be the substituted name", "myEvaluator", evaluator.getName());
    }

    /**
     * Simple EventEvaluator implementation used only for testing.
     */
    public static class DummyEvaluator implements EventEvaluator<Object> {
        private Context context;
        private String name;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        public Context getContext() {
            return this.context;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public boolean evaluate(Object event) {
            return false;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }
    }
}
