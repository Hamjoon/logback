package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.InterpretationContext;   // <-- corrected import
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock Context that returns a mutable evaluator map
        Context context = Mockito.mock(Context.class);
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        Mockito.when(context.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);

        // Mock EventEvaluator that also implements LifeCycle
        EventEvaluator<?> evaluator = Mockito.mock(EventEvaluator.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));
        Mockito.when(evaluator.getName()).thenReturn("testEval");

        // Mock InterpretationContext (the current class used by the handler)
        InterpretationContext intercon = Mockito.mock(InterpretationContext.class);
        Mockito.when(intercon.peekObject()).thenReturn(evaluator);

        // Instance of the handler under test – constructor now requires a Context
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        // Use reflection to inject the private fields required for postHandle
        Field evaluatorField = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
        evaluatorField.setAccessible(true);
        evaluatorField.set(handler, evaluator);

        Field contextField = EventEvaluatorModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(handler, context);

        Field inErrorField = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        // ----- Act -----------------------------------------------------------
        handler.postHandle(intercon, Mockito.mock(Model.class));

        // ----- Assert --------------------------------------------------------
        // 1. LifeCycle.start() should have been invoked
        LifeCycle lc = (LifeCycle) evaluator;
        Mockito.verify(lc).start();

        // 2. The evaluator should have been popped from the stack
        Mockito.verify(intercon).popObject();

        // 3. The evaluator map in the context must contain the new entry
        assertTrue("Evaluator map should contain the evaluator under its name",
                evaluatorMap.containsKey("testEval"));
        assertSame("Stored evaluator must be the same instance that was pushed",
                evaluator, evaluatorMap.get("testEval"));
    }
}
