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
        // Create the handler instance with the required Context
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // Act: invoke the protected method directly (test class is in the same package)
        Class<?> resultClass = handler.getSupportedModelClass();

        // Assert: the returned class must be PropertyModel.class
        assertEquals("The supported model class should be PropertyModel.class",
                     PropertyModel.class, resultClass);
    }
}
