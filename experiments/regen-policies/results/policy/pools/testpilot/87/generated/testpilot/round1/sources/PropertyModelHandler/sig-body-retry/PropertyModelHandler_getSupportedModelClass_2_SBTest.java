package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a suitable Context (using the default implementation)
        Context context = new ContextBase();

        // Create the handler with the required Context argument
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // Act: invoke the method we want to verify
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be PropertyModel.class
        assertEquals("The supported model class should be PropertyModel.class",
                     PropertyModel.class, supportedClass);
    }
}
