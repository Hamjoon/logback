package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class IfModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a Context (required by the IfModelHandler constructor)
        Context context = new ContextBase();

        // Act: instantiate the handler with the context and retrieve the supported model class
        IfModelHandler handler = new IfModelHandler(context);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: it must be exactly IfModel.class
        assertEquals("IfModelHandler should support IfModel class",
                     IfModel.class, supportedClass);
    }
}
