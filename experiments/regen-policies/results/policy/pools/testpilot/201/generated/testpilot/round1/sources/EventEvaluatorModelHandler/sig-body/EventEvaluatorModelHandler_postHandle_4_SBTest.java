package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link EventEvaluatorModelHandler#postHandle(ModelInterpretationContext, Model)} method.
 */
public class EventEvaluatorModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // Prepare a map that will be stored in the Context under CoreConstants.EVALUATOR_MAP
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();

        // Mock the Context to return the map when asked for the evaluator map
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);

        // Create a mock EventEvaluator that also implements LifeCycle
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = (EventEvaluator<Object>) Mockito.mock(
                EventEvaluator.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        // Stub the evaluator's name
        Mockito.when(evaluator.getName()).thenReturn("testEval");

        // Cast the mock to LifeCycle so we can verify start() is invoked
        LifeCycle evaluatorLifeCycle = (LifeCycle) evaluator;

        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);
        // The evaluator should be on top of the stack
        Mockito.when(mic.peekObject()).thenReturn(evaluator);
        // popObject() does nothing – we just need it to be callable
        Mockito.doNothing().when(mic).popObject();

        // The Model argument is not used by the method under test, so a simple mock suffices
        Model model = Mockito.mock(Model.class);

        // Instantiate the handler and invoke postHandle
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();
        handler.postHandle(mic, model);

        // Verify that the evaluator was started (LifeCycle.start() was called)
        Mockito.verify(evaluatorLifeCycle).start();

        // Verify that the evaluator was popped from the interpretation context stack
        Mockito.verify(mic).popObject();

        // Finally, assert that the evaluator was placed into the evaluator map with the correct name
        assertEquals("Evaluator should be stored in the map under its name",
                evaluator, evaluatorMap.get("testEval"));
    }
}
