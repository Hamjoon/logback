package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_SBTest {

    // Subclass that exposes the protected method as public for testing
    private static class TestHandler extends EventEvaluatorModelHandler {
        public Class<EventEvaluatorModel> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestHandler handler = new TestHandler();
        Class<EventEvaluatorModel> supportedClass = handler.exposeSupportedModelClass();
        assertEquals("The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class, supportedClass);
    }
}
