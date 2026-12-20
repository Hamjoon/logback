package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler under test
        IfModelHandler handler = new IfModelHandler();

        // Act: invoke the method that returns the supported model class
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be exactly IfModel.class
        assertEquals("IfModelHandler should support IfModel class", IfModel.class, supportedClass);
    }
}
