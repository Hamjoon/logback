package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.OnErrorEvaluator;
import org.junit.Test;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws Exception {
        // Set up a real Logback context and interpretation context
        ContextBase context = new ContextBase();
        InterpretationContext ic = new InterpretationContext(context);
        ModelInterpretationContext mic = new ModelInterpretationContext(ic);

        // Build a model that represents an <evaluator> element
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("myEval");
        model.setClazz(OnErrorEvaluator.class.getName()); // a concrete EventEvaluator implementation

        // Create the handler and inject the context
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();
        handler.setContext(context);   // ContextAwareBase provides this setter

        // Invoke the method under test
        handler.postHandle(mic, model);

        // Verify that the evaluator instance has been stored under the given name
        Object stored = ic.getObject("myEval");
        assertNotNull("Evaluator should be stored in the interpretation context", stored);
        assertTrue("Stored object must be an EventEvaluator", stored instanceof EventEvaluator);

        // Verify that the evaluator has been started (LifeCycle contract)
        EventEvaluator evaluator = (EventEvaluator) stored;
        assertTrue("Evaluator should be started after postHandle", ((LifeCycle) evaluator).isStarted());
    }
}
