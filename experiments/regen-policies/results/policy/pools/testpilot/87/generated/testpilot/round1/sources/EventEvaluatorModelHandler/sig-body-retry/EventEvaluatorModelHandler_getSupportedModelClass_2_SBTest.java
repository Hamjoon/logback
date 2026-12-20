package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Create a mock Context required by the EventEvaluatorModelHandler constructor
        Context mockContext = Mockito.mock(Context.class);

        // Instantiate the handler with the mocked Context
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(mockContext);

        // Invoke the protected method; it is accessible because this test class is in the same package
        Class<EventEvaluatorModel> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly EventEvaluatorModel.class
        assertEquals("The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class, supportedClass);
    }
}
