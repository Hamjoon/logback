package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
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
        // Arrange ------------------------------------------------------------
        // Mock the Logback Context required by the handler's constructor.
        Context context = Mockito.mock(Context.class);

        // Create the handler with the mocked Context.
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        // Mock the ModelInterpretationContext – we only need its object map.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Map<String, Object> objectMap = new HashMap<>();
        Mockito.when(mic.getObjectMap()).thenReturn(objectMap);

        // Mock the EventEvaluatorModel and the EventEvaluator it carries.
        EventEvaluatorModel model = Mockito.mock(EventEvaluatorModel.class);
        EventEvaluator evaluator = Mockito.mock(EventEvaluator.class);
        String evaluatorName = "myEvaluator";

        // The model should return its name and the evaluator instance.
        Mockito.when(model.getName()).thenReturn(evaluatorName);
        // In the Logback version used for the test the method is called getEvaluator().
        // If the API changes, adjust the method name accordingly.
        Mockito.when(model.getEvaluator()).thenReturn(evaluator);

        // Act ----------------------------------------------------------------
        handler.postHandle(mic, model);

        // Assert -------------------------------------------------------------
        // The evaluator should be stored in the context's object map under its name.
        assertThat(objectMap, hasKey(evaluatorName));
        assertSame(evaluator, objectMap.get(evaluatorName));

        // Additionally, the evaluator should have been started (LifeCycle.start()).
        Mockito.verify((LifeCycle) evaluator).start();
    }
}
