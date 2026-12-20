package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.InterpretationContextBase;   // <-- correct class in this project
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

        // Mock the InterpretationContext (the concrete class used by the library)
        InterpretationContextBase ic = mock(InterpretationContextBase.class);
        when(ic.getContext()).thenReturn(context);

        // Create a mock EventEvaluator that also implements LifeCycle
        @SuppressWarnings("unchecked")
        EventEvaluator<EventEvaluatorModel> evaluator = mock(EventEvaluator.class,
                withSettings().extraInterfaces(LifeCycle.class));
        when(evaluator.getName()).thenReturn("myEvaluator");

        // The handler expects the evaluator to be on top of the object stack
        when(ic.peekObject()).thenReturn(evaluator);

        // ----- Create the handler and inject the mocks -----------------------
        // The handler now requires a Context in its constructor
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        // Use reflection to set the private fields 'evaluator' and 'inError'
        Field evaluatorField = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
        evaluatorField.setAccessible(true);
        evaluatorField.set(handler, evaluator);

        Field inErrorField = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        // ----- Act ------------------------------------------------------------
        handler.postHandle(ic, mock(Model.class));

        // ----- Assert ---------------------------------------------------------
        // 1. The evaluator should have been started (LifeCycle.start())
        verify((LifeCycle) evaluator).start();

        // 2. The object should have been popped from the stack
        verify(ic).popObject();

        // 3. The evaluator map in the context must now contain the evaluator
        assertTrue("Evaluator map should contain the evaluator", evaluatorMap.containsKey("myEvaluator"));
        assertSame("Stored evaluator must be the same instance", evaluator, evaluatorMap.get("myEvaluator"));

        // 4. Verify the order of operations (peek -> pop -> start)
        InOrder inOrder = inOrder(ic, evaluator);
        inOrder.verify(ic).peekObject();
        inOrder.verify(ic).popObject();
        inOrder.verify((LifeCycle) evaluator).start();
    }
}
