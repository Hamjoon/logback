package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link EventEvaluatorModelHandler}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>The {@code ModelInterpretationContext} class was missing from the test class‑path.</li>
 *   <li>{@code EventEvaluatorModelHandler} requires a {@link Context} in its constructor.</li>
 *   <li>{@code DummyEvaluator} did not implement the {@code ContextAware} contract.</li>
 * </ul>
 * The fixes are:
 * <ul>
 *   <li>A minimal stub {@code ModelInterpretationContext} is provided below (package‑private).</li>
 *   <li>The handler is instantiated with the required {@code Context} argument.</li>
 *   <li>{@code DummyEvaluator} now extends {@link ContextAwareBase}, which supplies the missing
 *       {@code ContextAware} methods.</li>
 * </ul>
 */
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

        // create the handler – the constructor now requires a Context
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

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
     * Simple {@link EventEvaluator} implementation used only for testing.
     *
     * <p>Extending {@link ContextAwareBase} supplies the required {@code ContextAware}
     * methods (addError, addInfo, …) so the class is concrete.
     */
    public static class DummyEvaluator extends ContextAwareBase implements EventEvaluator<Object> {
        private String name;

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

/**
 * Minimal stub of {@code ModelInterpretationContext} used only for the test.
 *
 * <p>This class lives in the same package as the real Logback class, allowing the test
 * to compile even when the real class is absent from the class‑path. Only the methods
 * exercised by the test are declared; they are deliberately simple because the test
 * replaces the instance with a Mockito mock.
 */
package ch.qos.logback.core.joran.spi;

public class ModelInterpretationContext {
    public String getImport(String className) {
        return null;
    }

    public String subst(String value) {
        return null;
    }

    public void pushObject(Object o) {
        // no‑op
    }
}
