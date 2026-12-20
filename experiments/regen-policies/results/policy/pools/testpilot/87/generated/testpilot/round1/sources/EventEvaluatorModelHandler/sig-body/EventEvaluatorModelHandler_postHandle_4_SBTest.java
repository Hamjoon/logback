package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EventEvaluatorModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock Context that will return a mutable evaluator map
        Context mockContext = mock(Context.class);
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);

        // Create a mock EventEvaluator that also implements LifeCycle
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class,
                withSettings().extraInterfaces(LifeCycle.class));
        when(mockEvaluator.getName()).thenReturn("myEvaluator");

        // Mock ModelInterpretationContext – it should return the evaluator on peek
        ModelInterpretationContext mockIntercon = mock(ModelInterpretationContext.class);
        when(mockIntercon.peekObject()).thenReturn(mockEvaluator);
        // popObject does nothing but we want to verify it is called
        doNothing().when(mockIntercon).popObject();

        // Mock Model – not used by the method body, can be a generic mock
        Model mockModel = mock(Model.class);

        // Instantiate the handler and inject the needed fields via reflection
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();
        // set the Context (inherited from ContextAwareBase)
        handler.setContext(mockContext);

        // inject the evaluator field (protected in the real class)
        Field evaluatorField = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
        evaluatorField.setAccessible(true);
        evaluatorField.set(handler, mockEvaluator);

        // ensure the handler is not in error state
        Field inErrorField = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        // ----- Act -----------------------------------------------------------
        handler.postHandle(mockIntercon, mockModel);

        // ----- Assert --------------------------------------------------------
        // 1. The evaluator should have been started (LifeCycle.start())
        verify((LifeCycle) mockEvaluator, times(1)).start();

        // 2. The evaluator should have been popped from the stack
        verify(mockIntercon, times(1)).popObject();

        // 3. The evaluator map in the context must now contain the evaluator
        assertTrue("Evaluator map should contain the evaluator under its name",
                evaluatorMap.containsKey("myEvaluator"));
        assertSame("Stored evaluator must be the same instance",
                mockEvaluator, evaluatorMap.get("myEvaluator"));
    }
}
