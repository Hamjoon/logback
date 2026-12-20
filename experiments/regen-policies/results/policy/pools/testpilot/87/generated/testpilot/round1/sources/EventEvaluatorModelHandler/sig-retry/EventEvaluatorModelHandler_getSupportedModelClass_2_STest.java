package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // EventEvaluatorModelHandler requires a Context instance.
        Context context = new ContextBase();
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        // The protected method getSupportedModelClass() is visible because this test class
        // resides in the same package as the class under test.
        Class<? extends Model> supportedClass = handler.getSupportedModelClass();

        // Verify that the handler reports the correct model class.
        assertEquals("The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class, supportedClass);
    }
}
