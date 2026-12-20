package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // EventEvaluatorModelHandler is in the same package, so its protected method is accessible.
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Verify that the handler reports the correct model class.
        assertEquals("The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class, supportedClass);
    }
}
