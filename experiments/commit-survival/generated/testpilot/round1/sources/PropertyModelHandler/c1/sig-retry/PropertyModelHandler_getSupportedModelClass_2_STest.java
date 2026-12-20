package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a Context (required by the handler's constructor)
        ContextBase context = new ContextBase();

        // Create the handler with the required Context argument.
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // Act: invoke the protected method (accessible because the test is in the same package).
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the handler must report PropertyModel.class as the supported model type.
        assertEquals("Supported model class should be PropertyModel.class",
                     PropertyModel.class, supportedClass);
    }
}
