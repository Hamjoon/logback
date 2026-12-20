package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a Context (required by the handler's constructor)
        Context context = new ContextBase();
        // Create an instance of the handler under test with the required Context
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be PropertyModel.class
        assertEquals("The supported model class should be PropertyModel.class",
                     PropertyModel.class, supportedClass);
    }
}
