package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.ModelHandlerException;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorModelHandler_handle_3_SBTest {

    /**
     * Simple {@link EventEvaluator} implementation used only for the test.
     */
    public static class DummyEvaluator implements EventEvaluator<Object>, LifeCycle {
        private Context context;
        private String name;
        private boolean started = false;
        private boolean stopped = false;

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
            started = true;
        }

        @Override
        public void stop() {
            stopped = true;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return this.name;
        }
    }

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the ModelInterpretationContext
        ModelInterpretationContext intercon = Mockito.mock(ModelInterpretationContext.class);
        // import resolution – just return the same string
        Mockito.when(intercon.getImport(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));
        // variable substitution – just return the same string
        Mockito.when(intercon.subst(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // mock the EventEvaluatorModel
        EventEvaluatorModel model = Mockito.mock(EventEvaluatorModel.class);
        Mockito.when(model.getClassName()).thenReturn(DummyEvaluator.class.getName());
        Mockito.when(model.getName()).thenReturn("myDummyEvaluator");

        // mock the Context that will be injected into the evaluator
        Context mockContext = Mockito.mock(Context.class);

        // instantiate the handler and inject the mock Context via reflection
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();
        java.lang.reflect.Field ctxField = EventEvaluatorModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, mockContext);

        // capture the object that the handler pushes onto the interpretation stack
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.doNothing().when(intercon).pushObject(pushCaptor.capture());

        // ----- act -----------------------------------------------------------
        handler.handle(intercon, model);

        // ----- assert ---------------------------------------------------------
        // verify that pushObject was called exactly once
        Mockito.verify(intercon, Mockito.times(1)).pushObject(Mockito.any());

        // retrieve the pushed evaluator
        Object pushed = pushCaptor.getValue();
        assertThat(pushed, instanceOf(DummyEvaluator.class));

        DummyEvaluator evaluator = (DummyEvaluator) pushed;

        // the evaluator must have received the mock Context
        assertSame(mockContext, evaluator.getContext());

        // the evaluator's name must be the substituted name from the model
        assertEquals("myDummyEvaluator", evaluator.getName());
    }
}
