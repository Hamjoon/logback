package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JaninoEventEvaluatorBase#start()}.
 */
public class JaninoEventEvaluatorBase_start_1_STest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract base class via an anonymous subclass.
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {};

        // Supply a simple, always‑true expression that Janino can compile.
        evaluator.setExpression("return true;");

        // Invoke the method under test.
        evaluator.start();

        // The evaluator should now be marked as started.
        assertTrue("Evaluator should be started after a successful start()", evaluator.isStarted());

        // Verify that the compiled expression works as expected.
        ILoggingEvent mockEvent = Mockito.mock(ILoggingEvent.class);
        assertTrue("Evaluator should evaluate the expression to true", evaluator.evaluate(mockEvent));
    }
}
