package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Instantiate the handler (protected method is accessible within the same package)
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler() {
            // No additional behavior needed for this test
        };

        // Invoke the method under test
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly EventEvaluatorModel.class
        assertEquals("The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class, supportedClass);
    }
}
