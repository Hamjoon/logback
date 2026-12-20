package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InsertFromJNDIModelHandler#getSupportedModelClass()}.
 */
public class InsertFromJNDIModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a handler instance. The concrete handler expects a Context,
        // so we provide a mock to keep the test isolated.
        Context mockContext = Mockito.mock(Context.class);
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(mockContext);

        // Act: retrieve the supported model class.
        Class<? extends InsertFromJNDIModel> supportedClass = handler.getSupportedModelClass();

        // Assert: it must be exactly InsertFromJNDIModel.class.
        assertEquals("Supported model class should be InsertFromJNDIModel.class",
                InsertFromJNDIModel.class, supportedClass);
    }
}
