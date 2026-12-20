package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // EventEvaluatorModelHandler is a concrete class; we can instantiate it directly.
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();

        // The protected method getSupportedModelClass() is visible because this test class
        // resides in the same package as the class under test.
        Class<? extends Model> supportedClass = handler.getSupportedModelClass();

        // Verify that the handler reports the correct model class.
        assertEquals("The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class, supportedClass);
    }
}
