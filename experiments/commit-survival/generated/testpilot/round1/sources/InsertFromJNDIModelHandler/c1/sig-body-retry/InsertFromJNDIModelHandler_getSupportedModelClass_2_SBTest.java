package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InsertFromJNDIModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context and the handler instance
        Context mockContext = mock(Context.class);
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(mockContext);

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be InsertFromJNDIModel.class
        assertEquals("The supported model class should be InsertFromJNDIModel",
                     InsertFromJNDIModel.class, supportedClass);
    }
}
