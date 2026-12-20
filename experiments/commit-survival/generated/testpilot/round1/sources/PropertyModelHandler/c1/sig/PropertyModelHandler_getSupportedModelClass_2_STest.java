package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler.
        PropertyModelHandler handler = new PropertyModelHandler();

        // Act: invoke the protected method (accessible because the test is in the same package).
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the handler must report PropertyModel.class as the supported model type.
        assertEquals("Supported model class should be PropertyModel.class",
                     PropertyModel.class, supportedClass);
    }
}
