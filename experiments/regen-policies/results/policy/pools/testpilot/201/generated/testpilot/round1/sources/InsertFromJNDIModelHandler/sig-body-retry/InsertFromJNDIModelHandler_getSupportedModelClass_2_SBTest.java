package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a minimal Context instance required by the handler's constructor
        ContextBase context = new ContextBase();
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(context);

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be InsertFromJNDIModel.class
        assertEquals(
                "The supported model class should be InsertFromJNDIModel.class",
                InsertFromJNDIModel.class,
                supportedClass
        );
    }
}
