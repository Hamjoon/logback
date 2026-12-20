package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler.
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();

        // Act: invoke the protected method (accessible because the test resides in the same package).
        Class<EventEvaluatorModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be exactly EventEvaluatorModel.class.
        assertEquals("The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class, supportedClass);
    }
}
