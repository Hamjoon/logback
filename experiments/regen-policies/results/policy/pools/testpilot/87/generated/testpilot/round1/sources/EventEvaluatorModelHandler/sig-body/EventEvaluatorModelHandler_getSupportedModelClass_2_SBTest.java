package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Instantiate the handler (uses the default constructor)
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();

        // Invoke the protected method; it is accessible because this test class is in the same package
        Class<EventEvaluatorModel> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly EventEvaluatorModel.class
        assertEquals("The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class, supportedClass);
    }
}
