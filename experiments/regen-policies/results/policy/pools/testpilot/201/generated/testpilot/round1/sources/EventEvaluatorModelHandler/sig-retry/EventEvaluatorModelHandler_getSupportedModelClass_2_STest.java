package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a minimal Context required by the handler's constructor
        Context context = new ContextBase();
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the handler should report EventEvaluatorModel.class as the supported model class
        assertEquals("The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class, supportedClass);
    }
}
