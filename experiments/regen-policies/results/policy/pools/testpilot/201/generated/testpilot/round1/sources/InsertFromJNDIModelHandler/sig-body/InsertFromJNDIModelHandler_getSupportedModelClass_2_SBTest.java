package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create the handler instance (uses the default constructor)
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler();

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be InsertFromJNDIModel.class
        assertEquals("The supported model class should be InsertFromJNDIModel.class",
                     InsertFromJNDIModel.class, supportedClass);
    }
}
