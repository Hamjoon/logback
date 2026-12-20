package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Provide a concrete Context implementation required by the handler's constructor
        Context context = new ContextBase();

        // Instantiate the handler using the required Context argument.
        // An anonymous subclass is created because EventEvaluatorModelHandler is abstract.
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context) {
            // No additional behavior needed for this test
        };

        // Invoke the method under test
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly EventEvaluatorModel.class
        assertEquals("The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class, supportedClass);
    }
}
