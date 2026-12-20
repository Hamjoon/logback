package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@link EventEvaluatorModelHandler#postHandle(ModelInterpretationContext, Model)} method.
 */
public class EventEvaluatorModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();

        // Mock the ModelInterpretationContext – we only need its object map.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Map<String, Object> objectMap = new HashMap<>();
        Mockito.when(mic.getObjectMap()).thenReturn(objectMap);

        // Mock the EventEvaluatorModel and the EventEvaluator it carries.
        EventEvaluatorModel model = Mockito.mock(EventEvaluatorModel.class);
        EventEvaluator evaluator = Mockito.mock(EventEvaluator.class);
        String evaluatorName = "myEvaluator";

        Mockito.when(model.getEventEvaluator()).thenReturn(evaluator);
        Mockito.when(model.getName()).thenReturn(evaluatorName);

        // Act
        handler.postHandle(mic, model);

        // Assert – the evaluator should be stored in the context's object map under its name.
        assertThat(objectMap, hasKey(evaluatorName));
        assertSame(evaluator, objectMap.get(evaluatorName));

        // Additionally, the evaluator should have been started (LifeCycle.start()).
        Mockito.verify((LifeCycle) evaluator).start();
    }
}
