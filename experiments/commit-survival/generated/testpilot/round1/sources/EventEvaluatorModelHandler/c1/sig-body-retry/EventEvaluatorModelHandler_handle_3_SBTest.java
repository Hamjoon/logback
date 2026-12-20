package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EventEvaluatorBase;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests {@link EventEvaluatorModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class EventEvaluatorModelHandler_handle_3_SBTest {

    /**
     * A minimal {@link EventEvaluator} implementation used only for instantiation
     * via reflection inside the handler.
     */
    public static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            // No real evaluation logic needed for the test.
            return false;
        }
    }

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // 1. Create the handler and inject a mock Context via the constructor.
        Context context = mock(Context.class);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        // 2. Mock the ModelInterpretationContext.
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // getImport should return the same class name (no import translation)
        when(mic.getImport(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        // subst should simply return the supplied name (no variable substitution)
        when(mic.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        // Capture the object pushed onto the stack.
        ArgumentCaptor<Object> pushedCaptor = ArgumentCaptor.forClass(Object.class);
        doNothing().when(mic).pushObject(pushedCaptor.capture());

        // 3. Mock the EventEvaluatorModel.
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        String dummyClassName = DummyEvaluator.class.getName();
        when(model.getClassName()).thenReturn(dummyClassName);
        when(model.getName()).thenReturn("myEvaluator");

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.handle(mic, model);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // Verify that pushObject was called exactly once.
        verify(mic, times(1)).pushObject(any());

        // The captured object must be an instance of DummyEvaluator.
        Object pushed = pushedCaptor.getValue();
        assertThat(pushed, instanceOf(DummyEvaluator.class));

        DummyEvaluator evaluator = (DummyEvaluator) pushed;

        // The evaluator must have received the same Context instance.
        assertSame(context, evaluator.getContext());

        // The evaluator's name must be the substituted name from the model.
        assertEquals("myEvaluator", evaluator.getName());
    }
}
