package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EventEvaluatorModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context and make it return a mutable evaluator map
        Context context = mock(Context.class);
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(context.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);

        // Mock the ModelInterpretationContext (named InterpretationContext in the API)
        InterpretationContext intercon = mock(InterpretationContext.class);
        when(intercon.getContext()).thenReturn(context);

        // Create a mock EventEvaluator that also implements LifeCycle
        @SuppressWarnings("unchecked")
        EventEvaluator<EventEvaluatorModel> evaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
        when(evaluator.getName()).thenReturn("myEvaluator");

        // The handler expects the evaluator to be on top of the object stack
        when(intercon.peekObject()).thenReturn(evaluator);

        // ----- Create the handler and inject the mocks -----------------------
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();
        // set the context (inherited from ModelHandlerBase)
        handler.setContext(context);

        // Use reflection to set the private fields 'evaluator' and 'inError'
        Field evaluatorField = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
        evaluatorField.setAccessible(true);
        evaluatorField.set(handler, evaluator);

        Field inErrorField = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        // ----- Act ------------------------------------------------------------
        handler.postHandle(intercon, mock(Model.class));

        // ----- Assert ---------------------------------------------------------
        // 1. The evaluator should have been started (LifeCycle.start())
        verify((LifeCycle) evaluator).start();

        // 2. The object should have been popped from the stack
        verify(intercon).popObject();

        // 3. The evaluator map in the context must now contain the evaluator
        assertTrue("Evaluator map should contain the evaluator", evaluatorMap.containsKey("myEvaluator"));
        assertSame("Stored evaluator must be the same instance", evaluator, evaluatorMap.get("myEvaluator"));

        // 4. Verify the order of operations (peek -> pop -> start)
        InOrder inOrder = inOrder(intercon, evaluator);
        inOrder.verify(intercon).peekObject();
        inOrder.verify(intercon).popObject();
        inOrder.verify((LifeCycle) evaluator).start();
    }
}
