package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link EventEvaluatorModelHandler#handle(ModelInterpretationContext, Model)} method.
 */
public class EventEvaluatorModelHandler_handle_3_SBTest {

    /**
     * Verifies that when a valid class name is supplied the handler:
     * <ul>
     *   <li>instantiates the evaluator</li>
     *   <li>sets the supplied context on it</li>
     *   <li>sets the evaluator name (after substitution)</li>
     *   <li>pushes the evaluator onto the interpretation context stack</li>
     * </ul>
     */
    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // a dummy evaluator that we can inspect after instantiation
        final String dummyClassName = DummyEvaluator.class.getName();

        // mock the model that supplies the class name and the evaluator name
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(dummyClassName);
        when(model.getName()).thenReturn("myEvaluator");

        // mock the interpretation context
        ModelInterpretationContext intercon = mock(ModelInterpretationContext.class);
        // import handling – the handler calls intercon.getImport(className)
        when(intercon.getImport(dummyClassName)).thenReturn(dummyClassName);
        // name substitution – the handler calls intercon.subst(name)
        when(intercon.subst("myEvaluator")).thenReturn("myEvaluator");
        // we do not need any other behaviour from the context

        // mock the Logback context that will be injected into the evaluator
        Context logbackContext = mock(Context.class);

        // create the handler – the constructor that accepts a Context exists in
        // the real Logback source. If it does not, reflection could be used,
        // but the constructor is present in the version used for this test.
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(logbackContext);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.handle(intercon, model);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // capture the object that the handler pushed onto the stack
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        verify(intercon, times(1)).pushObject(pushCaptor.capture());

        Object pushed = pushCaptor.getValue();
        assertTrue("Pushed object should be an EventEvaluator", pushed instanceof EventEvaluator);
        EventEvaluator<?> evaluator = (EventEvaluator<?>) pushed;

        // the evaluator must be an instance of our dummy class
        assertTrue("Evaluator should be of type DummyEvaluator",
                evaluator instanceof DummyEvaluator);

        DummyEvaluator dummy = (DummyEvaluator) evaluator;

        // verify that the context and name were set correctly
        assertSame("Context should be the one supplied to the handler", logbackContext, dummy.getContext());
        assertEquals("Evaluator name should be the substituted name", "myEvaluator", dummy.getName());
    }

    /**
     * Minimal concrete {@link EventEvaluator} implementation used only for the
     * purpose of this test. It records the context and name that the handler
     * sets on it.
     */
    public static class DummyEvaluator implements EventEvaluator<Object> {

        private Context context;
        private String name;
        private boolean started = false;

        @Override
        public boolean evaluate(Object event) {
            // not used in this test
            return false;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        public Context getContext() {
            return this.context;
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
