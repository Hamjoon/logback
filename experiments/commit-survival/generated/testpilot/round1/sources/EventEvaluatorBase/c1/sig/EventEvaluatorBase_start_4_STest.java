package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EventEvaluatorBase#start()}.
 */
public class EventEvaluatorBase_start_4_STest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) When a Context is supplied the evaluator should start.
        // -------------------------------------------------
        EventEvaluatorBase<Object> evaluatorWithContext = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                return false;
            }
        };
        Context mockContext = Mockito.mock(Context.class);
        evaluatorWithContext.setContext(mockContext);
        evaluatorWithContext.start();

        assertThat("Evaluator should be started when a context is set", evaluatorWithContext.isStarted(), is(true));

        // -------------------------------------------------
        // 2) When no Context is supplied the evaluator must not start and must log an error.
        // -------------------------------------------------
        EventEvaluatorBase<Object> rawEvaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                return false;
            }
        };
        // Spy to capture the protected addError call
        EventEvaluatorBase<Object> evaluatorWithoutContext = Mockito.spy(rawEvaluator);

        // Do NOT set a context
        evaluatorWithoutContext.start();

        // verify that addError was invoked with a message containing "No context"
        Mockito.verify(evaluatorWithoutContext).addError(Mockito.argThat(msg -> msg != null && msg.contains("No context")));

        assertThat("Evaluator must NOT be started when no context is set", evaluatorWithoutContext.isStarted(), is(false));
    }
}
