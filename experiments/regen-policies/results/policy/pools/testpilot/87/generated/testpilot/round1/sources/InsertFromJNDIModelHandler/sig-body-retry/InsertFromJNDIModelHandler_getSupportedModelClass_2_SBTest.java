package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create the handler instance with a dummy Context
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(new ContextBase());

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<InsertFromJNDIModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be InsertFromJNDIModel.class
        assertNotNull("Supported model class should not be null", supportedClass);
        assertEquals("Supported model class should be InsertFromJNDIModel",
                InsertFromJNDIModel.class, supportedClass);
    }
}
