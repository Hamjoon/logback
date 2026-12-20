package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // EventEvaluatorModelHandler requires a Context instance.
        // ContextBase is a concrete implementation provided by Logback.
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(new ContextBase());

        // Retrieve the class that the handler claims to support.
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Verify that the handler reports the correct model class.
        assertEquals(
                "The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class,
                supportedClass
        );
    }
}
