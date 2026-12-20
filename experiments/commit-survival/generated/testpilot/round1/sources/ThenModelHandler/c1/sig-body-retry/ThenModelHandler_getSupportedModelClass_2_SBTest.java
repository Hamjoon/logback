package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThenModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a real Context (required by the handler's constructor)
        Context context = new ContextBase();

        // Act: instantiate the handler and invoke getSupportedModelClass()
        ThenModelHandler handler = new ThenModelHandler(context);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class should be exactly ThenModel.class
        assertEquals("ThenModelHandler should support ThenModel class", ThenModel.class, supportedClass);
    }
}
