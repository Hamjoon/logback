package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler
        IfModelHandler handler = new IfModelHandler();

        // Act: retrieve the supported model class
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: it must be exactly IfModel.class
        assertEquals("IfModelHandler should support IfModel class",
                     IfModel.class, supportedClass);
    }
}
