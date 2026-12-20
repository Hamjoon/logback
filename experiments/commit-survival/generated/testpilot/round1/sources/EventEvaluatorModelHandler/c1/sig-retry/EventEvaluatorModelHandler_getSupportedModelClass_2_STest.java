package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a Context (required by the handler's constructor)
        ContextBase context = new ContextBase();

        // Create the handler with the required Context argument.
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        // Act: invoke the protected method (accessible because the test resides in the same package).
        Class<EventEvaluatorModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be exactly EventEvaluatorModel.class.
        assertEquals(
                "The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class,
                supportedClass
        );
    }
}
